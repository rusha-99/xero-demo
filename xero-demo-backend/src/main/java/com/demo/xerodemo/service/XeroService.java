package com.demo.xerodemo.service;

import com.demo.xerodemo.config.XeroConfig;
import com.demo.xerodemo.model.TokenResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class XeroService {

    private final XeroConfig xeroConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // In-memory token store (use DB or Redis in production)
    private final AtomicReference<TokenResponse> tokenStore = new AtomicReference<>();
    private final AtomicReference<String> tenantIdStore = new AtomicReference<>();

    public XeroService(XeroConfig xeroConfig) {
        this.xeroConfig = xeroConfig;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // --- Build Authorization URL ---
    public String buildAuthorizationUrl(String state) {
        String scope = xeroConfig.getScopes().replace(",", " ");

        return UriComponentsBuilder
                .fromUriString(xeroConfig.getAuthUrl())
                .queryParam("response_type", "code")
                .queryParam("client_id", xeroConfig.getClientId())
                .queryParam("redirect_uri", xeroConfig.getRedirectUri())
                .queryParam("scope", scope)
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    // --- Exchange Auth Code for Tokens ---
    public TokenResponse exchangeCodeForToken(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", buildBasicAuthHeader());

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", xeroConfig.getRedirectUri());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<TokenResponse> response = restTemplate.postForEntity(
                xeroConfig.getTokenUrl(), request, TokenResponse.class
        );

        TokenResponse token = response.getBody();
        tokenStore.set(token);
        fetchAndStoreTenantId(token.getAccessToken());
        return token;
    }

    // --- Refresh Access Token ---
    public TokenResponse refreshToken() {
        TokenResponse current = tokenStore.get();
        if (current == null || current.getRefreshToken() == null) {
            throw new RuntimeException("No refresh token available. Please re-authenticate.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", buildBasicAuthHeader());

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", current.getRefreshToken());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<TokenResponse> response = restTemplate.postForEntity(
                xeroConfig.getTokenUrl(), request, TokenResponse.class
        );

        TokenResponse newToken = response.getBody();
        tokenStore.set(newToken);
        return newToken;
    }

    // --- Fetch Tenant ID (Xero Organisation) ---
    private void fetchAndStoreTenantId(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    xeroConfig.getConnectionsUrl(),
                    HttpMethod.GET,
                    request,
                    String.class
            );

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                throw new RuntimeException("Empty response received from Xero connections API");
            }

            JsonNode connections = objectMapper.readTree(responseBody);

            if (connections.isArray() && !connections.isEmpty()) {
                JsonNode firstConnection = connections.get(0);
                JsonNode tenantIdNode = firstConnection.get("tenantId");

                if (tenantIdNode != null && !tenantIdNode.isNull()) {
                    tenantIdStore.set(tenantIdNode.asText());
                } else {
                    throw new RuntimeException("tenantId not found in Xero connections response");
                }
            } else {
                throw new RuntimeException("No Xero connections found for the authenticated user");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch and store tenant ID from Xero", e);
        }
    }

    // --- Get Contacts from Xero ---
    public JsonNode getContacts() {
        return callXeroApi("/Contacts");
    }

    // --- Get Invoices from Xero ---
    public JsonNode getInvoices() {
        return callXeroApi("/Invoices");
    }

    // --- Get Accounts from Xero ---
    public JsonNode getAccounts() {
        return callXeroApi("/Accounts");
    }

    // --- Generic Xero API Call ---
    private JsonNode callXeroApi(String endpoint) {
        TokenResponse token = tokenStore.get();
        String tenantId = tenantIdStore.get();

        if (token == null || tenantId == null) {
            throw new RuntimeException("Not authenticated or Tenant ID missing. Please connect to Xero.");
        }

        return executeWithRetry(endpoint, token.getAccessToken(), tenantId, true);
    }

    private JsonNode executeWithRetry(String endpoint, String accessToken, String tenantId, boolean canRetry) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.set("Xero-Tenant-Id", tenantId);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);
        String url = xeroConfig.getApiBaseUrl() + endpoint;

        try {
            // Request as String to avoid Jackson instantiation errors on abstract JsonNode
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            // Manually parse the successful string into a JsonNode
            return objectMapper.readTree(response.getBody());

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("Xero API Error Output: " + errorBody);

            // If 401 and we haven't retried yet, refresh the token
            if (e.getStatusCode() == org.springframework.http.HttpStatus.UNAUTHORIZED && canRetry) {
                System.out.println("Attempting token refresh...");
                TokenResponse newToken = refreshToken();
                return executeWithRetry(endpoint, newToken.getAccessToken(), tenantId, false);
            }

            // If it's still a 401 after retry, it's likely a SCOPE issue (accounting.settings)
            throw new RuntimeException("Xero API call failed: " + e.getStatusCode() + " - " + errorBody, e);

        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during Xero API call", e);
        }
    }

    // --- Auth Status ---
    public boolean isAuthenticated() {
        return tokenStore.get() != null;
    }

    // --- Helper: Basic Auth Header ---
    private String buildBasicAuthHeader() {
        String credentials = xeroConfig.getClientId() + ":" + xeroConfig.getClientSecret();
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }
}
