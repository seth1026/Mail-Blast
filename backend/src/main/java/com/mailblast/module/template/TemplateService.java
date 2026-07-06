package com.mailblast.module.template;

import com.mailblast.common.exception.BusinessException;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.template.dto.CreateTemplateRequest;
import com.mailblast.module.template.dto.TemplateDto;
import com.mailblast.module.template.dto.UpdateTemplateRequest;
import com.mailblast.module.template.model.Template;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final TemplateRepository templateRepository;

    @Transactional(readOnly = true)
    public List<TemplateDto> getTemplates(User user) {
        return templateRepository.findByOrganizationIdAndDeletedAtIsNull(user.getOrganization().getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TemplateDto getTemplate(UUID id, User user) {
        return mapToDto(getTemplateEntity(id, user));
    }

    @Transactional
    public TemplateDto createTemplate(CreateTemplateRequest request, User user) {
        Template template = Template.builder()
                .organization(user.getOrganization())
                .createdBy(user)
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml() != null ? request.getBodyHtml() : "<p>AI Template</p>")
                .useAi(request.isUseAi())
                .aiPrompt(request.getAiPrompt())
                .resumeContext(request.getResumeContext())
                .signature(request.getSignature())
                .version(1)
                .build();

        return mapToDto(templateRepository.save(template));
    }

    @Transactional
    public TemplateDto updateTemplate(UUID id, UpdateTemplateRequest request, User user) {
        Template template = getTemplateEntity(id, user);

        template.setName(request.getName());
        template.setSubject(request.getSubject());
        if (request.getBodyHtml() != null) {
            template.setBodyHtml(request.getBodyHtml());
        }
        if (request.getUseAi() != null) {
            template.setUseAi(request.getUseAi());
        }
        if (request.getAiPrompt() != null) {
            template.setAiPrompt(request.getAiPrompt());
        }
        if (request.getResumeContext() != null) {
            template.setResumeContext(request.getResumeContext());
        }
        if (request.getSignature() != null) {
            template.setSignature(request.getSignature());
        }
        template.setVersion(template.getVersion() + 1);

        return mapToDto(templateRepository.save(template));
    }

    @Transactional
    public void deleteTemplate(UUID id, User user) {
        Template template = getTemplateEntity(id, user);
        template.setDeletedAt(OffsetDateTime.now());
        template.setActive(false);
        templateRepository.save(template);
    }

    public Template getTemplateEntity(UUID id, User user) {
        return templateRepository.findByIdAndOrganizationIdAndDeletedAtIsNull(id, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("Template not found"));
    }

    private TemplateDto mapToDto(Template template) {
        return TemplateDto.builder()
                .id(template.getId())
                .name(template.getName())
                .subject(template.getSubject())
                .bodyHtml(template.getBodyHtml())
                .useAi(template.isUseAi())
                .aiPrompt(template.getAiPrompt())
                .version(template.getVersion())
                .isActive(template.isActive())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .resumeContext(template.getResumeContext())
                .signature(template.getSignature())
                .build();
    }
}
