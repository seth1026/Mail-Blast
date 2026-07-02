package com.mailblast.module.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.mailblast.common.exception.BusinessException;
import com.mailblast.config.AppProperties;
import com.mailblast.config.security.JwtService;
import com.mailblast.module.auth.dto.GoogleLoginRequest;
import com.mailblast.module.auth.dto.JwtAuthResponse;
import com.mailblast.module.auth.dto.UserDto;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.organization.OrganizationRepository;
import com.mailblast.module.organization.model.Organization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.time.OffsetDateTime;
import com.mailblast.module.auth.model.OAuthToken;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OAuthTokenRepository oauthTokenRepository;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    @Transactional
    public JwtAuthResponse loginWithGoogle(GoogleLoginRequest request) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(appProperties.getGoogle().getClientId()))
                    .build();

            GoogleIdToken idToken = verifier.verify(request.getToken());
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                
                String email = payload.getEmail();
                String name = (String) payload.get("name");
                String pictureUrl = (String) payload.get("picture");

                User user = userRepository.findByEmail(email).orElseGet(() -> createNewUser(email, name, pictureUrl));
                
                // Update avatar/name if changed
                user.setName(name);
                user.setAvatarUrl(pictureUrl);
                user = userRepository.save(user);

                String accessToken = jwtService.generateAccessToken(user);
                String refreshToken = jwtService.generateRefreshToken(user);

                return JwtAuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .user(UserDto.builder()
                                .id(user.getId())
                                .orgId(user.getOrganization().getId())
                                .email(user.getEmail())
                                .name(user.getName())
                                .avatarUrl(user.getAvatarUrl())
                                .role(user.getRole())
                                .build())
                        .build();
            } else {
                throw new BusinessException("Invalid Google ID token.");
            }
        } catch (Exception e) {
            log.error("Google login failed", e);
            throw new BusinessException("Authentication failed: " + e.getMessage());
        }
    }

    private User createNewUser(String email, String name, String avatarUrl) {
        // Simple heuristic for org slug based on domain or email prefix
        String domain = email.substring(email.indexOf("@") + 1);
        String baseSlug = domain.equals("gmail.com") ? email.split("@")[0] : domain;
        final String finalSlug = baseSlug.replaceAll("[^a-zA-Z0-9-]", "-").toLowerCase();

        // Check if org with this slug exists
        Optional<Organization> existingOrg = organizationRepository.findBySlug(finalSlug);
        Organization org = existingOrg.orElseGet(() -> {
            Organization newOrg = Organization.builder()
                    .name(domain.equals("gmail.com") ? name + "'s Workspace" : domain + " Workspace")
                    .slug(finalSlug + "-" + UUID.randomUUID().toString().substring(0, 4))
                    .build();
            return organizationRepository.save(newOrg);
        });

        return User.builder()
                .organization(org)
                .email(email)
                .name(name)
                .avatarUrl(avatarUrl)
                .role("OWNER")
                .build();
    }

    public String getGoogleOAuthConnectUrl(User user) {
        com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow flow = new com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow.Builder(
                new NetHttpTransport(), new GsonFactory(),
                appProperties.getGmail().getClientId(),
                appProperties.getGmail().getClientSecret(),
                java.util.List.of("openid", "email", "https://www.googleapis.com/auth/gmail.send", "https://www.googleapis.com/auth/gmail.readonly")
        ).setAccessType("offline").setApprovalPrompt("force").build();

        // Pass user ID as state to link callback
        String redirectUri = appProperties.getFrontendUrl().split(",")[0] + "/settings"; // we will handle callback on frontend
        
        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(user.getId().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public boolean isGmailConnected(User user) {
        return oauthTokenRepository.findFirstByUserIdAndProvider(user.getId(), "GOOGLE").isPresent();
    }

    @Transactional(readOnly = true)
    public String getConnectedGmailEmail(User user) {
        return oauthTokenRepository.findFirstByUserIdAndProvider(user.getId(), "GOOGLE")
                .map(OAuthToken::getGmailEmail)
                .orElse(null);
    }

    @Transactional
    public void handleGoogleOAuthCallback(User user, String code) {
        try {
            String redirectUri = appProperties.getFrontendUrl().split(",")[0] + "/settings";
            
            com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow flow = new com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow.Builder(
                    new NetHttpTransport(), new GsonFactory(),
                    appProperties.getGmail().getClientId(),
                    appProperties.getGmail().getClientSecret(),
                    java.util.List.of("openid", "email", "https://www.googleapis.com/auth/gmail.send", "https://www.googleapis.com/auth/gmail.readonly")
            ).build();

            com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse response = flow.newTokenRequest(code)
                    .setRedirectUri(redirectUri)
                    .execute();

            // Get email from ID token if present
            String gmailEmail = user.getEmail();
            if (response.getIdToken() != null) {
                GoogleIdToken idToken = response.parseIdToken();
                if (idToken != null && idToken.getPayload().getEmail() != null) {
                    gmailEmail = idToken.getPayload().getEmail();
                }
            }

            // Encrypt tokens
            com.mailblast.common.utils.EncryptionUtils encryptionUtils = new com.mailblast.common.utils.EncryptionUtils();
            String encryptionKey = appProperties.getEncryption().getKey();
            
            String encryptedAccessToken = encryptionUtils.encrypt(response.getAccessToken(), encryptionKey);
            String encryptedRefreshToken = response.getRefreshToken() != null ? encryptionUtils.encrypt(response.getRefreshToken(), encryptionKey) : null;

            // Save or update token for user
            OAuthToken token = oauthTokenRepository.findFirstByUserIdAndProvider(user.getId(), "GOOGLE")
                    .orElse(OAuthToken.builder()
                            .user(user)
                            .provider("GOOGLE")
                            .build());

            token.setGmailEmail(gmailEmail);
            token.setAccessTokenEnc(encryptedAccessToken);
            if (encryptedRefreshToken != null) {
                token.setRefreshTokenEnc(encryptedRefreshToken);
            }
            if (response.getExpiresInSeconds() != null) {
                token.setExpiresAt(OffsetDateTime.now().plusSeconds(response.getExpiresInSeconds()));
            }

            oauthTokenRepository.save(token);

        } catch (Exception e) {
            log.error("Failed to exchange Google OAuth code", e);
            throw new BusinessException("Failed to connect Gmail account: " + e.getMessage());
        }
    }
}
