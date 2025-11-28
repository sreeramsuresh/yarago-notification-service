package com.yarago.notification.service;

import com.yarago.notification.dto.TemplateRequest;
import com.yarago.notification.dto.TemplateResponse;
import com.yarago.notification.entity.NotificationTemplate;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    private final NotificationTemplateRepository templateRepository;

    public TemplateResponse createTemplate(TemplateRequest request) {
        log.info("Creating template with code: {}", request.getTemplateCode());

        if (templateRepository.existsByTemplateCode(request.getTemplateCode())) {
            throw new RuntimeException("Template with code " + request.getTemplateCode() + " already exists");
        }

        // Extract variables from template body
        List<String> extractedVariables = extractVariables(request.getBody());

        NotificationTemplate template = NotificationTemplate.builder()
                .id(UUID.randomUUID().toString())
                .templateCode(request.getTemplateCode())
                .templateName(request.getTemplateName())
                .templateType(request.getTemplateType())
                .category(request.getCategory())
                .subject(request.getSubject())
                .body(request.getBody())
                .variables(extractedVariables)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        template = templateRepository.save(template);
        log.info("Template created successfully with ID: {}", template.getId());

        return mapToResponse(template);
    }

    public TemplateResponse updateTemplate(String templateCode, TemplateRequest request) {
        log.info("Updating template: {}", templateCode);

        NotificationTemplate template = templateRepository.findByTemplateCode(templateCode)
                .orElseThrow(() -> new RuntimeException("Template not found: " + templateCode));

        // Extract variables from template body
        List<String> extractedVariables = extractVariables(request.getBody());

        template.setTemplateName(request.getTemplateName());
        template.setTemplateType(request.getTemplateType());
        template.setCategory(request.getCategory());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        template.setVariables(extractedVariables);
        template.setIsActive(request.getIsActive());
        template.setUpdatedAt(LocalDateTime.now());

        template = templateRepository.save(template);
        log.info("Template updated successfully: {}", templateCode);

        return mapToResponse(template);
    }

    public TemplateResponse getTemplateByCode(String templateCode) {
        NotificationTemplate template = templateRepository.findByTemplateCode(templateCode)
                .orElseThrow(() -> new RuntimeException("Template not found: " + templateCode));
        return mapToResponse(template);
    }

    public List<TemplateResponse> getAllTemplates() {
        return StreamSupport.stream(templateRepository.findAll().spliterator(), false)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TemplateResponse> getTemplatesByType(NotificationType type) {
        return templateRepository.findByTemplateType(type).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TemplateResponse> getActiveTemplates() {
        return templateRepository.findByIsActive(true).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public String processTemplate(String templateCode, Map<String, String> params) {
        NotificationTemplate template = templateRepository.findByTemplateCode(templateCode)
                .orElseThrow(() -> new RuntimeException("Template not found: " + templateCode));

        String message = template.getBody();

        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }

        return message;
    }

    private List<String> extractVariables(String template) {
        List<String> variables = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\{([^}]+)\\}");
        Matcher matcher = pattern.matcher(template);

        while (matcher.find()) {
            variables.add(matcher.group(1));
        }

        return variables;
    }

    private TemplateResponse mapToResponse(NotificationTemplate template) {
        return TemplateResponse.builder()
                .id(template.getId())
                .templateCode(template.getTemplateCode())
                .templateName(template.getTemplateName())
                .templateType(template.getTemplateType())
                .category(template.getCategory())
                .subject(template.getSubject())
                .body(template.getBody())
                .variables(template.getVariables())
                .isActive(template.getIsActive())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}
