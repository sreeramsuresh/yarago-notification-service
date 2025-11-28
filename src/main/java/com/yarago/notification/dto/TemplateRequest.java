package com.yarago.notification.dto;

import com.yarago.notification.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateRequest {

    @NotBlank(message = "Template code is required")
    private String templateCode;

    @NotBlank(message = "Template name is required")
    private String templateName;

    @NotNull(message = "Template type is required")
    private NotificationType templateType;

    private String category;

    private String subject; // For email templates

    @NotBlank(message = "Template body is required")
    private String body;

    private List<String> variables;

    private Boolean isActive;
}
