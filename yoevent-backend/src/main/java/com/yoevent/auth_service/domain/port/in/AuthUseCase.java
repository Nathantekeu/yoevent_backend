package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.AuthResult;
import com.yoevent.auth_service.domain.model.RegisterCommand;
import java.util.UUID;

public interface AuthUseCase {
    AuthResult login(String email, String password);
    AuthResult superAdminLogin(String email, String password);
    AuthResult register(RegisterCommand command);
    AuthResult upgradeToOrganizer(UUID userId, String workspaceName, String type, String planName);
    AuthResult downgradeToIndividual(UUID userId);
}
