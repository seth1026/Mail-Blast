package com.mailblast.module.template;

import com.mailblast.module.template.model.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TemplateRepository extends JpaRepository<Template, UUID> {
    List<Template> findByOrganizationIdAndDeletedAtIsNull(UUID orgId);
    Optional<Template> findByIdAndOrganizationIdAndDeletedAtIsNull(UUID id, UUID orgId);
}
