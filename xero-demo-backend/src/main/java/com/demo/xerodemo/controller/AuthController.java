package com.demo.xerodemo.controller;

import com.demo.xerodemo.model.TokenResponse;
import com.demo.xerodemo.service.XeroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping
public class AuthController {

    private final XeroService xeroService;

    public AuthController(XeroService xeroService) {
        this.xeroService = xeroService;
    }

    // Step 1: Frontend calls this to get the Xero login URL
    @GetMapping("/auth/xero/url")
    public ResponseEntity<Map<String, String>> getAuthUrl() {
        String state = UUID.randomUUID().toString();
        String url = xeroService.buildAuthorizationUrl(state);
        return ResponseEntity.ok(Map.of("url", url, "state", state));
    }

    // Step 2: Xero redirects here after user logs in
    @GetMapping("/callback")
    public ResponseEntity<Void> handleCallback(
            @RequestParam String code,
            @RequestParam String state) {

        xeroService.exchangeCodeForToken(code);
        // Redirect to React frontend after successful auth
        return ResponseEntity.status(302)
                .location(URI.create("http://localhost:3000/dashboard"))
                .build();
    }

    // Check auth status
    @GetMapping("/auth/status")
    public ResponseEntity<Map<String, Boolean>> getAuthStatus() {
        return ResponseEntity.ok(Map.of("authenticated", xeroService.isAuthenticated()));
    }

    // Manually refresh token
    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponse> refreshToken() {
        return ResponseEntity.ok(xeroService.refreshToken());
    }
}
