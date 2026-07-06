package com.mailblast.module.recipient;

import com.mailblast.common.dto.ApiResponse;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.recipient.dto.CreateRecipientListRequest;
import com.mailblast.module.recipient.dto.CreateRecipientRequest;
import com.mailblast.module.recipient.dto.RecipientDto;
import com.mailblast.module.recipient.dto.RecipientListDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RecipientController {

    private final RecipientService recipientService;

    // --- Lists ---

    @GetMapping("/lists")
    public ResponseEntity<ApiResponse<List<RecipientListDto>>> getLists(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.getLists(user)));
    }

    @PostMapping("/lists")
    public ResponseEntity<ApiResponse<RecipientListDto>> createList(@Valid @RequestBody CreateRecipientListRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.createList(request, user)));
    }

    @PutMapping("/lists/{id}")
    public ResponseEntity<ApiResponse<RecipientListDto>> updateList(@PathVariable UUID id, @Valid @RequestBody com.mailblast.module.recipient.dto.UpdateRecipientListRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.updateList(id, request, user)));
    }

    @DeleteMapping("/lists/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteList(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        recipientService.deleteList(id, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/lists/{id}/recipients")
    public ResponseEntity<ApiResponse<Page<RecipientDto>>> getRecipientsByList(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.getRecipientsByList(id, user, PageRequest.of(page, size))));
    }

    // --- Recipients ---

    @GetMapping("/recipients")
    public ResponseEntity<ApiResponse<Page<RecipientDto>>> getRecipients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.getRecipients(user, PageRequest.of(page, size))));
    }

    @PostMapping("/recipients")
    public ResponseEntity<ApiResponse<RecipientDto>> createRecipient(@Valid @RequestBody CreateRecipientRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.createRecipient(request, user)));
    }

    @PutMapping("/recipients/{id}")
    public ResponseEntity<ApiResponse<RecipientDto>> updateRecipient(@PathVariable UUID id, @Valid @RequestBody CreateRecipientRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recipientService.updateRecipient(id, request, user)));
    }

    @DeleteMapping("/recipients/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecipient(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        recipientService.deleteRecipient(id, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
