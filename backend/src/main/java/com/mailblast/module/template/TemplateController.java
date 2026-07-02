package com.mailblast.module.template;

import com.mailblast.common.dto.ApiResponse;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.template.dto.CreateTemplateRequest;
import com.mailblast.module.template.dto.TemplateDto;
import com.mailblast.module.template.dto.UpdateTemplateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TemplateDto>>> getTemplates(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(templateService.getTemplates(user)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateDto>> getTemplate(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(templateService.getTemplate(id, user)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TemplateDto>> createTemplate(@Valid @RequestBody CreateTemplateRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(templateService.createTemplate(request, user)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateDto>> updateTemplate(@PathVariable UUID id, @Valid @RequestBody UpdateTemplateRequest request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(templateService.updateTemplate(id, request, user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        templateService.deleteTemplate(id, user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
