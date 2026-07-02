package com.mailblast.module.campaign;

import com.mailblast.common.dto.ApiResponse;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.campaign.dto.CampaignDto;
import com.mailblast.module.campaign.dto.CreateCampaignRequest;
import com.mailblast.module.campaign.dto.UpdateCampaignRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CampaignDto>>> getCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.getCampaigns(user, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CampaignDto>> getCampaign(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.getCampaign(id, user)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CampaignDto>> createCampaign(@Valid @RequestBody CreateCampaignRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.createCampaign(request, user)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CampaignDto>> updateCampaign(@PathVariable UUID id, @Valid @RequestBody UpdateCampaignRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.updateCampaign(id, request, user)));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<CampaignDto>> startCampaign(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.startCampaign(id, user)));
    }

    @PostMapping("/{id}/pause")
    public ResponseEntity<ApiResponse<CampaignDto>> pauseCampaign(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.pauseCampaign(id, user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCampaign(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        campaignService.deleteCampaign(id, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/{id}/recipients")
    public ResponseEntity<ApiResponse<Page<com.mailblast.module.campaign.dto.CampaignRecipientDto>>> getCampaignRecipients(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(campaignService.getCampaignRecipients(id, user, PageRequest.of(page, size))));
    }

    @PostMapping("/{id}/generate-ai")
    public ResponseEntity<ApiResponse<Void>> generateAiEmails(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        campaignService.generateAiEmails(id, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PutMapping("/{id}/recipients/{recipientId}")
    public ResponseEntity<ApiResponse<Void>> updateCampaignRecipient(
            @PathVariable UUID id,
            @PathVariable UUID recipientId,
            @Valid @RequestBody com.mailblast.module.campaign.dto.UpdateCampaignRecipientRequest request,
            @AuthenticationPrincipal User user) {
        campaignService.updateCampaignRecipient(id, recipientId, request, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
