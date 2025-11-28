package com.javagrunt.service.pipeline.github;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@Component
public class GitHubInstallationTokenService {

    private static final Logger log = LoggerFactory.getLogger(GitHubInstallationTokenService.class);

    private final GitHubAppJwtService jwtService;
    private final GitHubProperties properties;
    private final WebClient webClient;

    // naive in-memory cache
    private volatile String cachedToken;
    private volatile Instant cachedTokenExpiry;

    public GitHubInstallationTokenService(GitHubAppJwtService jwtService,
                                          GitHubProperties properties,
                                          WebClient.Builder builder) {
        this.jwtService = jwtService;
        this.properties = properties;
        this.webClient = builder
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    public Mono<String> getCentralInstallationToken() {
        if (cachedToken != null && cachedTokenExpiry != null &&
                cachedTokenExpiry.isAfter(Instant.now().plusSeconds(60))) {
            return Mono.just(cachedToken);
        }

        String jwt = jwtService.createAppJwt();
        long installationId = properties.app().centralInstallationId();

        return webClient.post()
                .uri("/app/installations/{id}/access_tokens", installationId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of())
                .retrieve()
                .bodyToMono(Map.class)
                .map(body -> {
                    String token = (String) body.get("token");
                    String expiresAt = (String) body.get("expires_at");
                    cachedToken = token;
                    cachedTokenExpiry = Instant.parse(expiresAt);
                    log.info("Got new installation token for central installation, expires at {}", expiresAt);
                    return token;
                });
    }
}
