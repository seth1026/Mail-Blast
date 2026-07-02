package com.mailblast.module.engine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailDispatchEvent {
    private UUID campaignRecipientId;
    private UUID campaignId;
    private UUID recipientId;
    private UUID templateId;
    private UUID oauthTokenId;
}
