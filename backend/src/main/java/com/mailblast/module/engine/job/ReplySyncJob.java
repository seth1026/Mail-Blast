package com.mailblast.module.engine.job;

import com.mailblast.module.auth.OAuthTokenRepository;
import com.mailblast.module.auth.model.OAuthToken;
import com.mailblast.module.engine.service.GmailApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
@Slf4j
public class ReplySyncJob implements Job {

    private final OAuthTokenRepository oauthTokenRepository;
    private final GmailApiService gmailApiService;
    private final com.mailblast.module.campaign.CampaignRecipientRepository campaignRecipientRepository;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting ReplySyncJob to scan for email replies...");

        List<OAuthToken> tokens = oauthTokenRepository.findAll();

        for (OAuthToken token : tokens) {
            try {
                int count = gmailApiService.syncReplies(token, campaignRecipientRepository);
                if (count > 0) {
                    log.info("Synced {} replies for user {}", count, token.getUser().getId());
                }
            } catch (Exception e) {
                log.error("Error syncing replies for token {}", token.getId(), e);
            }
        }
        
        log.info("Completed ReplySyncJob.");
    }
}
