package com.mailblast.module.engine.job;

import com.mailblast.config.RabbitMQConfig;
import com.mailblast.module.campaign.CampaignRecipientRepository;
import com.mailblast.module.campaign.CampaignRepository;
import com.mailblast.module.campaign.model.Campaign;
import com.mailblast.module.campaign.model.CampaignRecipient;
import com.mailblast.module.engine.dto.EmailDispatchEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
@Slf4j
public class CampaignProcessingJob implements Job {

    private final CampaignRepository campaignRepository;
    private final CampaignRecipientRepository campaignRecipientRepository;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting CampaignProcessingJob...");

        // 1. Find all active campaigns
        List<Campaign> runningCampaigns = campaignRepository.findByStatusAndDeletedAtIsNull("RUNNING");
        if (runningCampaigns.isEmpty()) {
            log.info("No running campaigns found.");
            return;
        }

        OffsetDateTime startOfDay = OffsetDateTime.now(ZoneOffset.UTC).with(LocalTime.MIN);
        OffsetDateTime endOfDay = OffsetDateTime.now(ZoneOffset.UTC).with(LocalTime.MAX);

        for (Campaign campaign : runningCampaigns) {
            try {
                processCampaign(campaign, startOfDay, endOfDay);
            } catch (Exception e) {
                log.error("Error processing campaign: {}", campaign.getId(), e);
            }
        }
    }

    private void processCampaign(Campaign campaign, OffsetDateTime startOfDay, OffsetDateTime endOfDay) {
        long sentToday = campaignRecipientRepository.countSentToday(campaign.getId(), startOfDay, endOfDay);
        int remainingQuota = (int) (campaign.getDailyLimit() - sentToday);

        if (remainingQuota <= 0) {
            log.info("Campaign {} has reached its daily limit of {}.", campaign.getId(), campaign.getDailyLimit());
            return;
        }

        // Fetch pending recipients up to the remaining quota
        List<CampaignRecipient> pendingRecipients = campaignRecipientRepository.findByCampaignIdAndStatus(
                campaign.getId(), "PENDING", PageRequest.of(0, remainingQuota));

        if (pendingRecipients.isEmpty()) {
            log.info("No pending recipients for campaign {}. Marking as COMPLETED.", campaign.getId());
            campaign.setStatus("COMPLETED");
            campaign.setCompletedAt(OffsetDateTime.now());
            campaignRepository.save(campaign);
            return;
        }

        for (CampaignRecipient cr : pendingRecipients) {
            EmailDispatchEvent event = EmailDispatchEvent.builder()
                    .campaignRecipientId(cr.getId())
                    .campaignId(campaign.getId())
                    .recipientId(cr.getRecipient().getId())
                    .templateId(campaign.getTemplate().getId())
                    .oauthTokenId(campaign.getOauthToken() != null ? campaign.getOauthToken().getId() : null)
                    .build();

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CAMPAIGN_EXCHANGE,
                    RabbitMQConfig.CAMPAIGN_ROUTING_KEY,
                    event
            );
            
            // Mark as sending or queued to avoid picking it up again next minute
                // We don't set status to QUEUED because of DB constraint, leaving as PENDING
                // The RabbitMQ listener will change it to SENT or FAILED
            campaignRecipientRepository.save(cr);
        }

        log.info("Queued {} emails for campaign {}", pendingRecipients.size(), campaign.getId());
    }
}
