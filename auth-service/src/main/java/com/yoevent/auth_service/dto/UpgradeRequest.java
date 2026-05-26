package com.yoevent.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class UpgradeRequest {
    private UUID userId;
    
    @NotBlank(message = "Workspace name cannot be blank")
    private String workspaceName;
    
    private String type; // INDIVIDUAL or ORGANIZATION
}
