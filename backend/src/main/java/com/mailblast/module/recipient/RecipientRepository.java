package com.mailblast.module.recipient;

import com.mailblast.module.recipient.model.Recipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, UUID> {
    Page<Recipient> findByOrganizationId(UUID orgId, Pageable pageable);
    List<Recipient> findByOrganizationIdAndListId(UUID orgId, UUID listId);
    Page<Recipient> findByOrganizationIdAndListId(UUID orgId, UUID listId, Pageable pageable);
    Optional<Recipient> findByIdAndOrganizationId(UUID id, UUID orgId);
    boolean existsByOrganizationIdAndEmail(UUID orgId, String email);
    
    void deleteAllByOrganizationIdAndListId(UUID orgId, UUID listId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE Recipient r SET r.list = null WHERE r.organization.id = :orgId AND r.list.id = :listId")
    void unlinkRecipientsFromList(@org.springframework.data.repository.query.Param("orgId") UUID orgId, @org.springframework.data.repository.query.Param("listId") UUID listId);
}
