package com.mailblast.module.auth;

import com.mailblast.module.auth.model.OAuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OAuthTokenRepository extends JpaRepository<OAuthToken, UUID> {
    Optional<OAuthToken> findFirstByUserIdAndProvider(UUID userId, String provider);
}
