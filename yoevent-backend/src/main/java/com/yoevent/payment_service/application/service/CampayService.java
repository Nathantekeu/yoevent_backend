package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.infrastructure.web.dto.CampayInitiateResponse;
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

    @Value("${campay.access-token:}")
    private String accessToken;

    @Value("${campay.base-url:https://demo.campay.net/api}")
    private String baseUrl;

    /**
     * Campay's collect/status/withdraw endpoints authenticate via the app's Permanent
     * Access Token sent as "Authorization: Token <token>" — NOT a Bearer token obtained
     * from /token/ (that short-lived token is rejected by these endpoints with a generic
     * "Authentication credentials were not provided" 401, confirmed against Campay directly).
     */
    private void setAuth(HttpHeaders headers) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new RuntimeException("Campay access token is not configured");
        }
        headers.set("Authorization", "Token " + accessToken);
    }

    public CampayInitiateResponse initiatePayment(String phone, BigDecimal amount,
                                                   String currency, String externalRef,
                                                   String description) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        setAuth(headers);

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
        HttpHeaders headers = new HttpHeaders();
        setAuth(headers);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/transaction/" + reference + "/",
                HttpMethod.GET, request, Map.class);
        return response.getBody() != null ? (Map<String, Object>) response.getBody() : Map.of();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> withdraw(String phone, BigDecimal amount, String currency, String externalRef, String description) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        setAuth(headers);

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
