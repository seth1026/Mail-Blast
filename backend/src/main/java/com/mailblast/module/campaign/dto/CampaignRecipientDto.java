package com.mailblast.module.campaign.dto;

import com.mailblast.module.recipient.dto.RecipientDto;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class CampaignRecipientDto {
    private UUID id;
    private UUID campaignId;
    private RecipientDto recipient;
    private String status;
    private String messageId;
    private String threadId;
    private String personalizedSubject;
    private String personalizedBody;
    private OffsetDateTime sentAt;
    private OffsetDateTime openedAt;
    private int openCount;
    private boolean replied;
    private OffsetDateTime repliedAt;
    private String bounceReason;
    private OffsetDateTime scheduledFor;
    private int retryCount;
    private String replyBody;
}
