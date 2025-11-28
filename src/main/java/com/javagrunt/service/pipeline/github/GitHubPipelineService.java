package com.javagrunt.service.pipeline.github;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class GitHubPipelineService {

    private static final Logger log = LoggerFactory.getLogger(GitHubPipelineService.class);

    private final GitHubProperties properties;
    private final GitHubInstallationTokenService tokenService;
    private final WebClient webClient;

    public GitHubPipelineService(GitHubProperties properties,
                                 GitHubInstallationTokenService tokenService,
                                 WebClient.Builder builder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.webClient = builder
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    public void triggerPipelineForTag(String repoFullName, String tagName) {
        var p = properties.pipelines();
        String path = String.format("/repos/%s/%s/actions/workflows/%s/dispatches",
                p.owner(), p.repo(), p.workflow());

        Map<String, Object> body = Map.of(
                "ref", p.ref(),
                "inputs", Map.of(
                        "target_repo", repoFullName,
                        "tag", tagName
                )
        );

        log.info("Triggering central workflow for repo={} tag={}", repoFullName, tagName);

        tokenService.getCentralInstallationToken()
                .flatMap(token -> webClient.post()
                        .uri(path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .toBodilessEntity())
                .doOnError(e -> log.error("Error triggering central workflow", e))
                .onErrorResume(e -> Mono.empty())
                .subscribe();
    }
}