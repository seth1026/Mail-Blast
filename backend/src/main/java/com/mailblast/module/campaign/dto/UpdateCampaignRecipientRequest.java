package com.mailblast.module.campaign.dto;

import lombok.Data;

@Data
public class UpdateCampaignRecipientRequest {
    private String personalizedSubject;
    private String personalizedBody;
}
