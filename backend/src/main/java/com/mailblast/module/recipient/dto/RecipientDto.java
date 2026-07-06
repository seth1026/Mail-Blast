package com.mailblast.module.recipient.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class RecipientDto {
    private UUID id;
    private UUID listId;
    private String email;
    private String firstName;
    private String lastName;
    private String company;
    private String role;
    private String jobDescription;
    private String techStack;
    private Map<String, Object> customFields;
    private OffsetDateTime createdAt;
}
