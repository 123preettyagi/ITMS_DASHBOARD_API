package com.example.auth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.dto.TokenResponse;
import com.example.auth.service.ItmsAuthService;

import jakarta.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/api/itms")
public class ItmsAuthController {

    private static final Logger logger =
            LoggerFactory.getLogger(ItmsAuthController.class);

    private final ItmsAuthService authService;

    public ItmsAuthController(ItmsAuthService authService) {
        this.authService = authService;
    }

    // Get client IP
    private String getClientIp(HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");

        if (ip != null && !ip.isBlank()) {
            return ip.split(",")[0].trim();
        }

        ip = request.getHeader("X-Real-IP");

        if (ip != null && !ip.isBlank()) {
            return ip.trim();
        }

        return request.getRemoteAddr();
    }

    @GetMapping("/token")
    public TokenResponse token(HttpServletRequest request) {

        String clientIp = getClientIp(request);

        logger.info("ITMS Token API called from IP: {}", clientIp);

        return new TokenResponse(authService.getToken());
    }

    @PostMapping("/token/refresh")
    public TokenResponse refresh(HttpServletRequest request) {

        String clientIp = getClientIp(request);

        logger.info("ITMS Token Refresh API called from IP: {}", clientIp);

        return new TokenResponse(authService.refreshToken());
    }
}