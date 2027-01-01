package com.example.auth.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.example.auth.config.ParivahanProperties;
import com.example.auth.dto.TokenResponse;
import com.example.auth.exception.ParivahanApiException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class ParivahanTokenService {

    private static final Logger log = LoggerFactory.getLogger(ParivahanTokenService.class);
    private static final long DEFAULT_TTL_SECONDS = 240;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ParivahanProperties properties;
    private final Duration refreshSkew;
    private final Object lock = new Object();

    private volatile CachedToken cachedToken;

    public ParivahanTokenService(@Qualifier("parivahanRestTemplate") RestTemplate restTemplate,
                                 ObjectMapper objectMapper,
                                 ParivahanProperties properties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.refreshSkew = Duration.ofSeconds(properties.getTokenRefreshSkewSeconds());
    }

    /** Returns a valid token, fetching a new one if the cached one is expired / about to expire. */
    public String getToken() {
        CachedToken current = cachedToken;
        if (current != null && !current.isExpiring(refreshSkew)) {
            return current.token();
        }
        synchronized (lock) {
            current = cachedToken;
            if (current != null && !current.isExpiring(refreshSkew)) {
                return current.token();
            }
            return fetchAndCache();
        }
    }

    public void invalidate() {
        cachedToken = null;
    }

    private String fetchAndCache() {
        String url = properties.getToken().getUrl();
        log.info("Fetching ITMS JWT token from {}", url);
        try {
            ResponseEntity<TokenResponse> response = restTemplate.getForEntity(url, TokenResponse.class);
            TokenResponse body = response.getBody();
            if (body == null || body.jwtToken() == null || body.jwtToken().isBlank()) {
                throw new ParivahanApiException("Token endpoint returned an empty jwtToken");
            }
            String token = body.jwtToken().trim();
            Instant expiresAt = extractExpiry(token);
            cachedToken = new CachedToken(token, expiresAt);
            log.info("ITMS token acquired. expiresAt={}", expiresAt);
            return token;
        } catch (RestClientException e) {
            throw new ParivahanApiException("Failed to fetch ITMS token from " + url, e);
        }
    }

    /** Reads the exp claim from the JWT payload without verifying the signature. */
    private Instant extractExpiry(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length < 2) {
                return Instant.now().plusSeconds(DEFAULT_TTL_SECONDS);
            }
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = objectMapper.readTree(new String(payload, StandardCharsets.UTF_8));
            JsonNode exp = node.get("exp");
            if (exp != null && exp.canConvertToLong()) {
                return Instant.ofEpochSecond(exp.asLong());
            }
        } catch (Exception e) {
            log.warn("Could not parse exp from JWT, using default TTL of {}s: {}", DEFAULT_TTL_SECONDS, e.getMessage());
        }
        return Instant.now().plusSeconds(DEFAULT_TTL_SECONDS);
    }

    private record CachedToken(String token, Instant expiresAt) {
        boolean isExpiring(Duration skew) {
            return Instant.now().plus(skew).isAfter(expiresAt);
        }
    }
    
}