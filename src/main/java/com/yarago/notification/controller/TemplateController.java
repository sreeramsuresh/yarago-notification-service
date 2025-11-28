package com.yarago.notification.controller;

import com.yarago.notification.dto.TemplateRequest;
import com.yarago.notification.dto.TemplateResponse;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.service.TemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
@Slf4j
public class TemplateController {

    private final TemplateService templateService;

    @PostMapping
    public ResponseEntity<TemplateResponse> createTemplate(
            @Valid @RequestBody TemplateRequest request) {
        log.info("REST request to create template: {}", request.getTemplateCode());
        TemplateResponse response = templateService.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{templateCode}")
    public ResponseEntity<TemplateResponse> updateTemplate(
            @PathVariable String templateCode,
            @Valid @RequestBody TemplateRequest request) {
        log.info("REST request to update template: {}", templateCode);
        TemplateResponse response = templateService.updateTemplate(templateCode, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{templateCode}")
    public ResponseEntity<TemplateResponse> getTemplateByCode(@PathVariable String templateCode) {
        log.info("REST request to get template: {}", templateCode);
        TemplateResponse response = templateService.getTemplateByCode(templateCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TemplateResponse>> getAllTemplates(
            @RequestParam(required = false) NotificationType type,
            @RequestParam(required = false) Boolean active) {
        log.info("REST request to get templates - type: {}, active: {}", type, active);

        List<TemplateResponse> responses;
        if (type != null) {
            responses = templateService.getTemplatesByType(type);
        } else if (Boolean.TRUE.equals(active)) {
            responses = templateService.getActiveTemplates();
        } else {
            responses = templateService.getAllTemplates();
        }

        return ResponseEntity.ok(responses);
    }
}
