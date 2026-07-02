package com.mailblast.module.dashboard.dto;

import lombok.Builder;

@Builder
public record DashboardMetricsDto(
        long totalCampaigns,
        long activeCampaigns,
        long totalEmailsSent,
        long totalEmailsOpened,
        long totalEmailsReplied,
        double openRate,
        double replyRate
) {}
