package com.mailblast.module.auth;

import com.mailblast.common.dto.ApiResponse;
import com.mailblast.module.auth.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/oauth/gmail")
@RequiredArgsConstructor
public class OAuthController {

    private final AuthService authService;

    @GetMapping("/connect")
    public ResponseEntity<ApiResponse<String>> getConnectUrl(@AuthenticationPrincipal User user) {
        String url = authService.getGoogleOAuthConnectUrl(user);
        return ResponseEntity.ok(ApiResponse.success(url));
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getStatus(@AuthenticationPrincipal User user) {
        boolean connected = authService.isGmailConnected(user);
        String email = connected ? authService.getConnectedGmailEmail(user) : null;
        return ResponseEntity.ok(ApiResponse.success(java.util.Map.of("connected", connected, "email", email != null ? email : "")));
    }

    @PostMapping("/callback")
    public ResponseEntity<ApiResponse<Void>> handleCallback(@AuthenticationPrincipal User user, @RequestBody CallbackRequest request) {
        authService.handleGoogleOAuthCallback(user, request.code());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    public record CallbackRequest(String code) {}
}
