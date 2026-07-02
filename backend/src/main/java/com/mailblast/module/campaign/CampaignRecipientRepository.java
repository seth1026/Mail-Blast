package com.mailblast.module.campaign;

import com.mailblast.module.campaign.model.CampaignRecipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CampaignRecipientRepository extends JpaRepository<CampaignRecipient, UUID> {
    Page<CampaignRecipient> findByCampaignId(UUID campaignId, Pageable pageable);
    long countByCampaignId(UUID campaignId);

    List<CampaignRecipient> findByCampaignIdAndStatus(UUID campaignId, String status, Pageable pageable);

    @Query("SELECT COUNT(cr) FROM CampaignRecipient cr WHERE cr.campaign.id = :campaignId AND cr.sentAt >= :startOfDay AND cr.sentAt <= :endOfDay")
    long countSentToday(@Param("campaignId") UUID campaignId, @Param("startOfDay") OffsetDateTime startOfDay, @Param("endOfDay") OffsetDateTime endOfDay);

    Optional<CampaignRecipient> findByMessageId(String messageId);
    Optional<CampaignRecipient> findByThreadId(String threadId);

    @Query("SELECT COUNT(cr) FROM CampaignRecipient cr WHERE cr.campaign.organization.id = :orgId")
    long countByCampaignOrganizationId(@Param("orgId") UUID orgId);

    @Query("SELECT COUNT(cr) FROM CampaignRecipient cr WHERE cr.campaign.organization.id = :orgId AND cr.status IN ('SENT', 'OPENED', 'REPLIED')")
    long countEmailsSentByOrganizationId(@Param("orgId") UUID orgId);

    @Query("SELECT COUNT(cr) FROM CampaignRecipient cr WHERE cr.campaign.organization.id = :orgId AND cr.openedAt IS NOT NULL")
    long countEmailsOpenedByOrganizationId(@Param("orgId") UUID orgId);

    @Query("SELECT COUNT(cr) FROM CampaignRecipient cr WHERE cr.campaign.organization.id = :orgId AND cr.replied = true")
    long countEmailsRepliedByOrganizationId(@Param("orgId") UUID orgId);
}
