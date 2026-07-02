package com.mailblast.module.dashboard;

import com.mailblast.module.campaign.CampaignRecipientRepository;
import com.mailblast.module.campaign.CampaignRepository;
import com.mailblast.module.dashboard.dto.DashboardMetricsDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final CampaignRepository campaignRepository;
    private final CampaignRecipientRepository campaignRecipientRepository;

    @Transactional(readOnly = true)
    public DashboardMetricsDto getOrganizationMetrics(UUID orgId) {
        log.info("Fetching dashboard metrics for organization: {}", orgId);

        long totalCampaigns = campaignRepository.countByOrganizationIdAndDeletedAtIsNull(orgId);
        long activeCampaigns = campaignRepository.countByOrganizationIdAndStatusAndDeletedAtIsNull(orgId, "RUNNING");

        long totalSent = campaignRecipientRepository.countEmailsSentByOrganizationId(orgId);
        long totalOpened = campaignRecipientRepository.countEmailsOpenedByOrganizationId(orgId);
        long totalReplied = campaignRecipientRepository.countEmailsRepliedByOrganizationId(orgId);

        double openRate = totalSent > 0 ? ((double) totalOpened / totalSent) * 100.0 : 0.0;
        double replyRate = totalSent > 0 ? ((double) totalReplied / totalSent) * 100.0 : 0.0;

        return DashboardMetricsDto.builder()
                .totalCampaigns(totalCampaigns)
                .activeCampaigns(activeCampaigns)
                .totalEmailsSent(totalSent)
                .totalEmailsOpened(totalOpened)
                .totalEmailsReplied(totalReplied)
                .openRate(Math.round(openRate * 10.0) / 10.0) // Round to 1 decimal place
                .replyRate(Math.round(replyRate * 10.0) / 10.0)
                .build();
    }
}
