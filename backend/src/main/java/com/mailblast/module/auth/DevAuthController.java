package com.mailblast.module.auth;

import com.mailblast.config.security.JwtService;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.organization.OrganizationRepository;
import com.mailblast.module.organization.model.Organization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dev")
@Profile("dev") // Only active in development mode
@RequiredArgsConstructor
@Slf4j
public class DevAuthController {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> devLogin(@RequestParam(defaultValue = "test@example.com") String email) {
        log.warn("DEV LOGIN triggered for email: {}", email);

        String domain = email.substring(email.indexOf("@") + 1);

        // Find or create organization
        Optional<Organization> orgOpt = organizationRepository.findBySlug(domain);
        Organization org;
        if (orgOpt.isEmpty()) {
            org = Organization.builder()
                    .name(domain.split("\\.")[0] + " Workspace")
                    .slug(domain)
                    .build();
            org = organizationRepository.save(org);
        } else {
            org = orgOpt.get();
        }

        // Find or create user
        Optional<User> userOpt = userRepository.findByEmail(email);
        User user;
        if (userOpt.isEmpty()) {
            user = User.builder()
                    .email(email)
                    .name("Dev User")
                    .organization(org)
                    .build();
            user = userRepository.save(user);
        } else {
            user = userOpt.get();
        }

        // Generate JWT Token
        String jwt = jwtService.generateAccessToken(user);

        return ResponseEntity.ok(
            com.mailblast.common.dto.ApiResponse.success(Map.of(
                "message", "WARNING: This is a Dev-only endpoint.",
                "token", jwt,
                "user", Map.of(
                        "id", user.getId(),
                        "email", user.getEmail(),
                        "orgId", user.getOrganization().getId()
                )
            ))
        );
    }
}
