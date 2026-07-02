package com.mailblast.module.recipient;

import com.mailblast.module.recipient.model.RecipientList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecipientListRepository extends JpaRepository<RecipientList, UUID> {
    List<RecipientList> findByOrganizationId(UUID orgId);
    Optional<RecipientList> findByIdAndOrganizationId(UUID id, UUID orgId);
}
