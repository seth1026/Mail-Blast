package com.mailblast.module.template.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class TemplateDto {
    private UUID id;
    private String name;
    private String subject;
    private String bodyHtml;
    private boolean useAi;
    private String aiPrompt;
    private String resumeContext;
    private String signature;
    private int version;
    private boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
