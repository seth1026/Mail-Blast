package com.mailblast.module.auth;

import com.mailblast.common.dto.ApiResponse;
import com.mailblast.module.auth.dto.GoogleLoginRequest;
import com.mailblast.module.auth.dto.JwtAuthResponse;
import com.mailblast.module.auth.dto.UserDto;
import com.mailblast.module.auth.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        JwtAuthResponse response = authService.loginWithGoogle(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal User user) {
        UserDto userDto = UserDto.builder()
                .id(user.getId())
                .orgId(user.getOrganization().getId())
                .email(user.getEmail())
                .name(user.getName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .build();
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }
}
