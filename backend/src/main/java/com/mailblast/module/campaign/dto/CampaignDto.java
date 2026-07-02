package com.mailblast.module.campaign.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class CampaignDto {
    private UUID id;
    private UUID templateId;
    private UUID oauthTokenId;
    private String name;
    private String status;
    private String subject;
    private int dailyLimit;
    private OffsetDateTime scheduledAt;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
