package com.mailblast.module.template.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateTemplateRequest {
    @NotBlank(message = "Template name is required")
    private String name;

    @NotBlank(message = "Subject is required")
    private String subject;

    private String bodyHtml;

    private boolean useAi;
    
    private String aiPrompt;
    
    private String resumeContext;

    private String signature;
}
