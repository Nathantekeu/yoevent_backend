package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.CertificateRequest;
import com.yoevent.event_service.infrastructure.web.dto.CertificateResponse;
import java.util.List;
import java.util.UUID;

public interface CertificateUseCase {
    List<CertificateResponse> findAll();
    List<CertificateResponse> findByEventId(UUID eventId);
    List<CertificateResponse> findByAttendeeId(UUID attendeeId);
    CertificateResponse findById(UUID id);
    CertificateResponse issue(CertificateRequest request);
    CertificateResponse update(UUID id, CertificateRequest request);
    void revoke(UUID id);
    void deleteById(UUID id);
}
