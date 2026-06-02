package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.model.Tenant;
import java.util.List;

public interface TokenPort {
    String generateToken(User user, Tenant tenant, List<String> roleNames);
}
