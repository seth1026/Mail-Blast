package com.mailblast.module.campaign.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateCampaignRequest {
    private String name;
    private String subject;
    private UUID templateId;
    private UUID oauthTokenId;
    private UUID listId; // to add more recipients

    @Min(value = 1, message = "Daily limit must be at least 1")
    @Max(value = 500, message = "Daily limit cannot exceed 500")
    private Integer dailyLimit;
}
