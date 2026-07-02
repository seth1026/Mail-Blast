package com.mailblast.module.campaign;

import com.mailblast.module.campaign.model.Campaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    Page<Campaign> findByOrganizationIdAndDeletedAtIsNull(UUID orgId, Pageable pageable);
    Optional<Campaign> findByIdAndOrganizationIdAndDeletedAtIsNull(UUID id, UUID orgId);
    List<Campaign> findByStatusAndDeletedAtIsNull(String status);
    long countByOrganizationIdAndDeletedAtIsNull(UUID orgId);
    long countByOrganizationIdAndStatusAndDeletedAtIsNull(UUID orgId, String status);
}
