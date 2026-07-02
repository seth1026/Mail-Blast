package com.mailblast.module.campaign.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateCampaignRequest {
    @NotBlank(message = "Campaign name is required")
    private String name;

    @NotBlank(message = "Subject is required")
    private String subject;

    private UUID templateId;
    private UUID oauthTokenId;
    private UUID listId; // to automatically pull recipients

    @Min(value = 1, message = "Daily limit must be at least 1")
    @Max(value = 500, message = "Daily limit cannot exceed 500")
    private int dailyLimit = 50;
}
