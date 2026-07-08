package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterCommand {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String password;
    private String workspaceName;
    private String type;
    private String logo;
    private String bannerUrl;
    private Boolean isAttendee;
}
