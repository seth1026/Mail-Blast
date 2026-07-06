package com.mailblast.module.recipient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class CreateRecipientRequest {
    private UUID listId;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    private String firstName;
    private String lastName;
    private String company;
    private String role;
    private String techStack;
    private String jobDescription;
    private Map<String, Object> customFields;
}
