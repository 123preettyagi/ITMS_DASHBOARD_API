package com.example.auth.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.example.auth.config.ItmsProperties;
import com.example.auth.dto.AuthRequest;
import com.example.auth.dto.AuthResponse;
import com.example.auth.dto.ItmsErrorResponse;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ItmsAuthService {

    private static final Logger log =
            LoggerFactory.getLogger(ItmsAuthService.class);

    private final RestTemplate restTemplate;
    private final ItmsProperties props;
    private final ObjectMapper objectMapper;

    private final AtomicReference<CachedToken> cache =
            new AtomicReference<>();

    // Constructor injection with explicit bean selection
    public ItmsAuthService(
            @Qualifier("itmsRestTemplate") RestTemplate restTemplate,
            ItmsProperties props,
            ObjectMapper objectMapper) {

        this.restTemplate = restTemplate;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    public String getToken() {

        CachedToken current = cache.get();

        if (current != null && current.isValid()) {
            return current.token();
        }

        synchronized (this) {

            current = cache.get();

            if (current != null && current.isValid()) {
                return current.token();
            }

            String token = authenticate();
            cache.set(new CachedToken(token, computeExpiry()));

            return token;
        }
    }

    public String refreshToken() {

        synchronized (this) {

            String token = authenticate();
            cache.set(new CachedToken(token, computeExpiry()));

            return token;
        }
    }

    public void invalidateCache() {
        cache.set(null);
    }

    private Instant computeExpiry() {

        return Instant.now()
                .plusSeconds(props.getTokenTtlSeconds())
                .minusSeconds(props.getRefreshBufferSeconds());
    }

    private String authenticate() {

        AuthRequest payload = new AuthRequest(
                props.getGroupName(),
                props.getAppName(),
                props.getPassword());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AuthRequest> entity =
                new HttpEntity<>(payload, headers);

        String url = props.getBaseUrl()
                + props.getAuthenticatePath();

        try {

            ResponseEntity<AuthResponse> response =
                    restTemplate.postForEntity(
                            url, entity, AuthResponse.class);

            AuthResponse body = response.getBody();

            if (body == null || body.jwtToken() == null
                    || body.jwtToken().isBlank()) {

                throw new ItmsAuthException(
                        HttpStatus.BAD_GATEWAY,
                        "ITMS returned an empty jwtToken");
            }

            log.debug("Fetched new ITMS token (valid ~{}s)",
                    props.getTokenTtlSeconds());

            return body.jwtToken();

        } catch (HttpStatusCodeException ex) {

            int rawStatus = ex.getStatusCode().value();

            HttpStatus mapped = HttpStatus.resolve(rawStatus);

            if (mapped == null) {
                mapped = HttpStatus.BAD_GATEWAY;
            }

            String desc = extractErrorDesc(
                    ex.getResponseBodyAsString(),
                    ex.getStatusText());

            log.warn("ITMS auth failed: status={} desc={}",
                    rawStatus, desc);

            throw new ItmsAuthException(mapped, desc);

        } catch (ResourceAccessException ex) {

            log.error("ITMS auth network failure", ex);

            throw new ItmsAuthException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "ITMS endpoint unreachable: " + ex.getMessage());
        }
    }

    private String extractErrorDesc(
            String responseBody, String fallback) {

        if (responseBody != null && !responseBody.isBlank()) {

            try {

                ItmsErrorResponse err =
                        objectMapper.readValue(
                                responseBody,
                                ItmsErrorResponse.class);

                if (err.statusDesc() != null
                        && !err.statusDesc().isBlank()) {

                    return err.statusDesc();
                }

            } catch (Exception ignored) {
                // Use fallback message
            }
        }

        return (fallback != null && !fallback.isBlank())
                ? fallback : responseBody;
    }

    private record CachedToken(
            String token, Instant expiresAt) {

        boolean isValid() {
            return Instant.now().isBefore(expiresAt);
        }
    }
}