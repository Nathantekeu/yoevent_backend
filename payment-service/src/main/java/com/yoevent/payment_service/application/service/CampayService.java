package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.infrastructure.web.dto.CampayInitiateResponse;
import com.yoevent.payment_service.infrastructure.web.dto.CampayTokenResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampayService {

    private final RestTemplate restTemplate;

    @Value("${campay.app-username:}")
    private String appUsername;

    @Value("${campay.app-password:}")
    private String appPassword;

    @Value("${campay.base-url:https://demo.campay.net/api}")
    private String baseUrl;

    private String getToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = Map.of("username", appUsername, "password", appPassword);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        CampayTokenResponse response = restTemplate.postForObject(
                baseUrl + "/token/", request, CampayTokenResponse.class);
        if (response == null || response.getToken() == null) {
            throw new RuntimeException("Failed to obtain Campay auth token");
        }
        return response.getToken();
    }

    public CampayInitiateResponse initiatePayment(String phone, BigDecimal amount,
                                                   String currency, String externalRef,
                                                   String description) {
        String token = getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        Map<String, Object> body = Map.of(
                "amount", amount.toBigInteger().toString(),
                "currency", currency != null ? currency.toUpperCase() : "XAF",
                "from", phone,
                "description", description,
                "external_reference", externalRef
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        CampayInitiateResponse response = restTemplate.postForObject(
                baseUrl + "/collect/", request, CampayInitiateResponse.class);
        if (response == null) {
            throw new RuntimeException("Campay payment initiation returned no response");
        }
        log.info("Campay payment initiated: reference={}, operator={}", response.getReference(), response.getOperator());
        return response;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getTransactionStatus(String reference) {
        String token = getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/transaction/" + reference + "/",
                HttpMethod.GET, request, Map.class);
        return response.getBody() != null ? (Map<String, Object>) response.getBody() : Map.of();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> withdraw(String phone, BigDecimal amount, String currency, String externalRef, String description) {
        String token = getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        Map<String, Object> body = Map.of(
                "amount", amount.toBigInteger().toString(),
                "currency", currency != null ? currency.toUpperCase() : "XAF",
                "to", phone,
                "description", description,
                "external_reference", externalRef
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        log.info("Sending Campay withdraw request to {}/withdraw/", baseUrl);
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/withdraw/", HttpMethod.POST, request, Map.class);
        return response.getBody() != null ? (Map<String, Object>) response.getBody() : Map.of();
    }
}
