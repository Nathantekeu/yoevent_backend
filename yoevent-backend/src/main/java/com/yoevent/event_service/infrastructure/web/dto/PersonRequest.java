package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class PersonRequest {
    private UUID tenantId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UUID organizationId;
    private String jobTitle;
    private String bio;
    private String profilePhoto;
}
