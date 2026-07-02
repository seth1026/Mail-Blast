package com.mailblast.module.engine.listener;

import com.mailblast.config.RabbitMQConfig;
import com.mailblast.module.auth.OAuthTokenRepository;
import com.mailblast.module.auth.model.OAuthToken;
import com.mailblast.module.campaign.CampaignRecipientRepository;
import com.mailblast.module.campaign.model.CampaignRecipient;
import com.mailblast.module.engine.dto.EmailDispatchEvent;
import com.mailblast.module.engine.service.GmailApiService;
import com.mailblast.module.engine.service.TemplateRenderingService;
import com.mailblast.module.template.TemplateRepository;
import com.mailblast.module.template.model.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Optional;

import com.mailblast.config.AppProperties;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailDispatchListener {

    private final CampaignRecipientRepository campaignRecipientRepository;
    private final TemplateRepository templateRepository;
    private final OAuthTokenRepository oauthTokenRepository;
    private final TemplateRenderingService templateRenderingService;
    private final GmailApiService gmailApiService;
    private final AppProperties appProperties;

    @RabbitListener(queues = RabbitMQConfig.CAMPAIGN_QUEUE)
    @org.springframework.transaction.annotation.Transactional
    public void handleEmailDispatch(EmailDispatchEvent event) {
        log.info("Received EmailDispatchEvent for CampaignRecipient: {}", event.getCampaignRecipientId());

        Optional<CampaignRecipient> crOpt = campaignRecipientRepository.findById(event.getCampaignRecipientId());
        if (crOpt.isEmpty()) {
            log.warn("CampaignRecipient {} not found. Skipping.", event.getCampaignRecipientId());
            return;
        }

        CampaignRecipient cr = crOpt.get();

        try {
            Template template = templateRepository.findById(event.getTemplateId()).orElseThrow();
            OAuthToken token = event.getOauthTokenId() != null 
                    ? oauthTokenRepository.findById(event.getOauthTokenId()).orElse(null) 
                    : null;

            // 1. Render Template with Tracking Pixel
            TemplateRenderingService.RenderedEmail renderedEmail = templateRenderingService.renderForCampaignRecipient(
                    template, cr, appProperties.getBackendUrl());

            // 2. Send Email via Gmail API (or mock if no token)
            String messageId;
            String threadId;
            if (token != null) {
                GmailApiService.GmailResponse response = gmailApiService.sendEmail(token, cr.getRecipient().getEmail(), renderedEmail.subject(), renderedEmail.bodyHtml());
                messageId = response.messageId();
                threadId = response.threadId();
            } else {
                log.warn("Mock sending email to {} because no Gmail token is connected.", cr.getRecipient().getEmail());
                messageId = "mock-message-id";
                threadId = "mock-thread-id";
            }

            // 3. Update Status
            cr.setStatus("SENT");
            cr.setMessageId(messageId);
            cr.setThreadId(threadId);
            cr.setSentAt(OffsetDateTime.now());
            campaignRecipientRepository.save(cr);

            log.info("Successfully sent email for CampaignRecipient: {}", cr.getId());

        } catch (Exception e) {
            log.error("Failed to send email for CampaignRecipient: {}", cr.getId(), e);
            cr.setRetryCount(cr.getRetryCount() + 1);
            if (cr.getRetryCount() >= 3) {
                cr.setStatus("FAILED");
            } else {
                cr.setStatus("PENDING"); // Requeue logic will pick it up next time
            }
            campaignRecipientRepository.save(cr);
        }
    }
}
