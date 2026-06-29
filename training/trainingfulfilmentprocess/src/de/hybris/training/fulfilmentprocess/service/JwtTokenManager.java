package de.hybris.training.fulfilmentprocess.service;

import de.hybris.platform.util.Config;
import org.apache.log4j.Logger;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Logs into Spring Boot once, caches the JWT,
 * and auto-refreshes before it expires.
 */
public class JwtTokenManager {

    private static final Logger LOG = Logger.getLogger(JwtTokenManager.class);

    // Refresh 5 minutes before expiry
    private static final long BUFFER_MS = 5 * 60 * 1000L;

    // Injected from spring XML
    private String loginUrl;
    private String username;
    private String password;

    // In-memory cache
    private String cachedToken    = null;
    private long   tokenExpiresAt = 0L;

    private final RestTemplate restTemplate = new RestTemplate();


    // Called by FraudCheckAction — returns a valid JWT always
    public synchronized String getValidToken() {
        if (needsRefresh()) {
            LOG.info("[JWT] Fetching fresh token from Spring Boot...");
            fetchToken();
        }
        return cachedToken;
    }

    // Call this if Spring Boot returns 401
    public synchronized void invalidate() {
        LOG.warn("[JWT] Token invalidated, will re-fetch next call");
        cachedToken    = null;
        tokenExpiresAt = 0L;
    }

    private boolean needsRefresh() {
        if (cachedToken == null) return true;
        long timeLeft = tokenExpiresAt - System.currentTimeMillis();
        return timeLeft < BUFFER_MS;
    }

    private void fetchToken() {
        try {
            // Build login request body
            Map<String, String> credentials = new HashMap<>();
            setUsername(Config.getParameter("springboot.api.username"));
            setPassword(Config.getParameter("springboot.api.password"));
            setLoginUrl(Config.getParameter("springboot.api.login.url"));
            credentials.put("username", username);
            credentials.put("password", password);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(credentials, headers);

            // POST /api/auth/login
            ResponseEntity<Map> response = restTemplate.postForEntity(loginUrl, request, Map.class);

            // Parse response: {success, message, data:{token, expiresIn}}
            Map<String, Object> body = response.getBody();
            Map<String, Object> data = (Map<String, Object>) body.get("data");

            cachedToken    = (String) data.get("token");
            long expiresIn = ((Number) data.get("expiresIn")).longValue();
            tokenExpiresAt = System.currentTimeMillis() + expiresIn;

            LOG.info("[JWT] Token cached. Valid for "
                    + (expiresIn / 1000 / 60) + " minutes");

        } catch (Exception e) {
            LOG.error("[JWT] Login to Spring Boot failed: " + e.getMessage(), e);
            throw new RuntimeException("JWT login failed", e);
        }
    }

    // Spring XML setters
    public void setLoginUrl(String u)
    { this.loginUrl = u;
    }
    public void setUsername(String u)
    { this.username = u; }
    public void setPassword(String p)
    { this.password = p; }
}