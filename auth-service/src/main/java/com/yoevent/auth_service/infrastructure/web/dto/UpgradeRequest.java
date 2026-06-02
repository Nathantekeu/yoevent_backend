package com.yoevent.auth_service.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class UpgradeRequest {
    @NotBlank(message = "Workspace name cannot be blank")
    private String workspaceName;

    private String type;     // INDIVIDUAL or ORGANIZATION
    private String planName; // FREE, BASIC, PREMIUM — defaults to FREE if absent
}