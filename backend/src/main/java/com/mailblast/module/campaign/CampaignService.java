package com.mailblast.module.campaign;

import com.mailblast.common.exception.BusinessException;
import com.mailblast.module.auth.OAuthTokenRepository;
import com.mailblast.module.auth.model.OAuthToken;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.campaign.dto.CampaignDto;
import com.mailblast.module.campaign.dto.CreateCampaignRequest;
import com.mailblast.module.campaign.dto.UpdateCampaignRequest;
import com.mailblast.module.campaign.model.Campaign;
import com.mailblast.module.campaign.model.CampaignRecipient;
import com.mailblast.module.recipient.RecipientRepository;
import com.mailblast.module.recipient.model.Recipient;
import com.mailblast.module.template.TemplateRepository;
import com.mailblast.module.template.model.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.mailblast.module.campaign.dto.CampaignRecipientDto;
import com.mailblast.module.campaign.dto.UpdateCampaignRecipientRequest;
import com.mailblast.module.engine.service.GroqApiService;
import com.mailblast.module.engine.service.TemplateRenderingService;
import com.mailblast.module.recipient.dto.RecipientDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignRecipientRepository campaignRecipientRepository;
    private final TemplateRepository templateRepository;
    private final OAuthTokenRepository oauthTokenRepository;
    private final RecipientRepository recipientRepository;
    private final GroqApiService groqApiService;
    private final TemplateRenderingService templateRenderingService;

    @Transactional(readOnly = true)
    public Page<CampaignDto> getCampaigns(User user, Pageable pageable) {
        return campaignRepository.findByOrganizationIdAndDeletedAtIsNull(user.getOrganization().getId(), pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public CampaignDto getCampaign(UUID id, User user) {
        return mapToDto(getCampaignEntity(id, user));
    }

    @Transactional
    public CampaignDto createCampaign(CreateCampaignRequest request, User user) {
        Template template = null;
        if (request.getTemplateId() != null) {
            template = templateRepository.findByIdAndOrganizationIdAndDeletedAtIsNull(request.getTemplateId(), user.getOrganization().getId())
                    .orElseThrow(() -> new BusinessException("Template not found"));
        }

        OAuthToken oauthToken = null;
        if (request.getOauthTokenId() != null) {
            oauthToken = oauthTokenRepository.findById(request.getOauthTokenId())
                    .filter(t -> t.getUser().getId().equals(user.getId()))
                    .orElseThrow(() -> new BusinessException("OAuth token not found"));
        } else {
            // Automatically select the user's Google OAuth token
            oauthToken = oauthTokenRepository.findFirstByUserIdAndProvider(user.getId(), "GOOGLE").orElse(null);
        }

        Campaign campaign = Campaign.builder()
                .organization(user.getOrganization())
                .createdBy(user)
                .template(template)
                .oauthToken(oauthToken)
                .name(request.getName())
                .subject(request.getSubject())
                .dailyLimit(request.getDailyLimit())
                .build();

        campaign = campaignRepository.save(campaign);

        // Auto-pull recipients from list if provided
        if (request.getListId() != null) {
            attachRecipientsFromList(campaign, request.getListId(), user.getOrganization().getId());
        }

        return mapToDto(campaign);
    }

    @Transactional
    public CampaignDto updateCampaign(UUID id, UpdateCampaignRequest request, User user) {
        Campaign campaign = getCampaignEntity(id, user);

        if (!"DRAFT".equals(campaign.getStatus()) && !"PAUSED".equals(campaign.getStatus())) {
            throw new BusinessException("Can only update campaigns in DRAFT or PAUSED state");
        }

        if (request.getName() != null) campaign.setName(request.getName());
        if (request.getSubject() != null) campaign.setSubject(request.getSubject());
        if (request.getDailyLimit() != null) campaign.setDailyLimit(request.getDailyLimit());

        if (request.getTemplateId() != null) {
            Template template = templateRepository.findByIdAndOrganizationIdAndDeletedAtIsNull(request.getTemplateId(), user.getOrganization().getId())
                    .orElseThrow(() -> new BusinessException("Template not found"));
            campaign.setTemplate(template);
        }

        if (request.getOauthTokenId() != null) {
            OAuthToken oauthToken = oauthTokenRepository.findById(request.getOauthTokenId())
                    .filter(t -> t.getUser().getId().equals(user.getId()))
                    .orElseThrow(() -> new BusinessException("OAuth token not found"));
            campaign.setOauthToken(oauthToken);
        }

        campaign = campaignRepository.save(campaign);

        if (request.getListId() != null) {
            attachRecipientsFromList(campaign, request.getListId(), user.getOrganization().getId());
        }

        return mapToDto(campaign);
    }

    @Transactional
    public CampaignDto startCampaign(UUID id, User user) {
        Campaign campaign = getCampaignEntity(id, user);
        
        if (!"DRAFT".equals(campaign.getStatus()) && !"PAUSED".equals(campaign.getStatus())) {
            throw new BusinessException("Only DRAFT or PAUSED campaigns can be started");
        }
        
        campaign.setStatus("RUNNING");
        if (campaign.getStartedAt() == null) {
            campaign.setStartedAt(OffsetDateTime.now());
        }
        
        return mapToDto(campaignRepository.save(campaign));
    }

    @Transactional
    public CampaignDto pauseCampaign(UUID id, User user) {
        Campaign campaign = getCampaignEntity(id, user);
        
        if (!"RUNNING".equals(campaign.getStatus())) {
            throw new BusinessException("Only RUNNING campaigns can be paused");
        }
        
        campaign.setStatus("PAUSED");
        
        return mapToDto(campaignRepository.save(campaign));
    }

    @Transactional
    public void deleteCampaign(UUID id, User user) {
        Campaign campaign = getCampaignEntity(id, user);
        campaign.setDeletedAt(OffsetDateTime.now());
        campaign.setStatus("CANCELLED");
        campaignRepository.save(campaign);
    }

    @Transactional(readOnly = true)
    public Page<CampaignRecipientDto> getCampaignRecipients(UUID campaignId, User user, Pageable pageable) {
        Campaign campaign = getCampaignEntity(campaignId, user);
        return campaignRecipientRepository.findByCampaignId(campaign.getId(), pageable)
                .map(this::mapToCampaignRecipientDto);
    }

    @Transactional
    public void generateAiEmails(UUID campaignId, User user) {
        Campaign campaign = getCampaignEntity(campaignId, user);
        Template template = campaign.getTemplate();
        
        if (template == null || !template.isUseAi() || template.getAiPrompt() == null) {
            throw new BusinessException("Campaign template is not configured for AI personalization");
        }

        List<CampaignRecipient> recipients = campaignRecipientRepository.findByCampaignIdAndStatus(campaign.getId(), "PENDING", Pageable.unpaged());
        
        for (CampaignRecipient cr : recipients) {
            // Render the prompt with recipient's specific variables (e.g. {{company}}, {{role}})
            TemplateRenderingService.RenderedEmail renderedPrompt = templateRenderingService.render(
                    Template.builder().subject("").bodyHtml(template.getAiPrompt()).build(), 
                    cr.getRecipient()
            );
            
            String userPromptBase = "You are provided with structured information about the candidate and the opportunity.\n\n" +
                    "Some fields may be empty.\n\n" +
                    "Only use the information that is available.\n\n" +
                    "Never mention that information is missing.\n\n" +
                    "If a recruiter name is available, address the email personally.\n\n" +
                    "Otherwise, address the hiring team naturally.\n\n" +
                    "If a job description is available, tailor the email to it.\n\n" +
                    "Otherwise, infer the most relevant accomplishments from the resume based on the template instructions.\n\n" +
                    "If a company name is available, mention it naturally.\n\n" +
                    "Do not invent information about the company.\n\n" +
                    "Candidate Resume:\n\n" +
                    (template.getResumeContext() != null ? template.getResumeContext() : "") + "\n\n" +
                    "Company Name:\n\n" +
                    (cr.getRecipient().getCompany() != null ? cr.getRecipient().getCompany() : "") + "\n\n" +
                    "Recruiter Name (Optional):\n\n" +
                    (cr.getRecipient().getFirstName() != null ? cr.getRecipient().getFirstName() + " " + cr.getRecipient().getLastName() : "") + "\n\n" +
                    "Job Title (Optional):\n\n" +
                    (cr.getRecipient().getRole() != null ? cr.getRecipient().getRole() : "") + "\n\n" +
                    "Job Description (Optional):\n\n" +
                    (cr.getRecipient().getJobDescription() != null ? cr.getRecipient().getJobDescription() : "") + "\n\n" +
                    "Follow the template instructions below.\n\n" +
                    renderedPrompt.bodyHtml();

            // Call Groq API
            String personalizedBody = groqApiService.generatePersonalizedEmail(userPromptBase);
            
            // Append Signature
            if (template.getSignature() != null && !template.getSignature().isBlank()) {
                personalizedBody += "<br><br>" + groqApiService.markdownToHtml(template.getSignature());
            }
            
            // Save to DB
            cr.setPersonalizedBody(personalizedBody);
            // Subject remains static based on template, or can be added to Groq prompt later
            cr.setPersonalizedSubject(templateRenderingService.render(template, cr.getRecipient()).subject());
        }
        
        campaignRecipientRepository.saveAll(recipients);
    }

    @Transactional
    public void updateCampaignRecipient(UUID campaignId, UUID recipientId, UpdateCampaignRecipientRequest request, User user) {
        Campaign campaign = getCampaignEntity(campaignId, user);
        CampaignRecipient cr = campaignRecipientRepository.findById(recipientId)
                .filter(r -> r.getCampaign().getId().equals(campaign.getId()))
                .orElseThrow(() -> new BusinessException("Campaign recipient not found"));
                
        cr.setPersonalizedSubject(request.getPersonalizedSubject());
        cr.setPersonalizedBody(request.getPersonalizedBody());
        
        campaignRecipientRepository.save(cr);
    }

    private void attachRecipientsFromList(Campaign campaign, UUID listId, UUID orgId) {
        List<Recipient> recipients = recipientRepository.findByOrganizationIdAndListId(orgId, listId);
        
        List<CampaignRecipient> newCampaignRecipients = recipients.stream().map(recipient -> 
                CampaignRecipient.builder()
                        .campaign(campaign)
                        .recipient(recipient)
                        .status("PENDING")
                        .build()
        ).collect(Collectors.toList());

        // In a real prod scenario, we might want to check for duplicates before saving
        // or rely on the unique constraint (campaign_id, recipient_id) and catch exceptions.
        try {
            campaignRecipientRepository.saveAll(newCampaignRecipients);
        } catch (Exception e) {
            log.warn("Failed to attach some recipients to campaign {} (possible duplicates)", campaign.getId());
        }
    }

    private Campaign getCampaignEntity(UUID id, User user) {
        return campaignRepository.findByIdAndOrganizationIdAndDeletedAtIsNull(id, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("Campaign not found"));
    }

    private CampaignDto mapToDto(Campaign campaign) {
        return CampaignDto.builder()
                .id(campaign.getId())
                .templateId(campaign.getTemplate() != null ? campaign.getTemplate().getId() : null)
                .oauthTokenId(campaign.getOauthToken() != null ? campaign.getOauthToken().getId() : null)
                .name(campaign.getName())
                .status(campaign.getStatus())
                .subject(campaign.getSubject())
                .dailyLimit(campaign.getDailyLimit())
                .scheduledAt(campaign.getScheduledAt())
                .startedAt(campaign.getStartedAt())
                .completedAt(campaign.getCompletedAt())
                .createdAt(campaign.getCreatedAt())
                .updatedAt(campaign.getUpdatedAt())
                .build();
    }

    private CampaignRecipientDto mapToCampaignRecipientDto(CampaignRecipient cr) {
        return CampaignRecipientDto.builder()
                .id(cr.getId())
                .campaignId(cr.getCampaign().getId())
                .recipient(RecipientDto.builder()
                        .id(cr.getRecipient().getId())
                        .email(cr.getRecipient().getEmail())
                        .firstName(cr.getRecipient().getFirstName())
                        .lastName(cr.getRecipient().getLastName())
                        .company(cr.getRecipient().getCompany())
                        .role(cr.getRecipient().getRole())
                        .techStack(cr.getRecipient().getTechStack())
                        .build())
                .status(cr.getStatus())
                .messageId(cr.getMessageId())
                .threadId(cr.getThreadId())
                .personalizedSubject(cr.getPersonalizedSubject())
                .personalizedBody(cr.getPersonalizedBody())
                .sentAt(cr.getSentAt())
                .openedAt(cr.getOpenedAt())
                .openCount(cr.getOpenCount())
                .replied(cr.isReplied())
                .repliedAt(cr.getRepliedAt())
                .bounceReason(cr.getBounceReason())
                .scheduledFor(cr.getScheduledFor())
                .retryCount(cr.getRetryCount())
                .replyBody(cr.getReplyBody())
                .build();
    }
}
