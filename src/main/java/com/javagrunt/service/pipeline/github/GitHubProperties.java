package com.javagrunt.service.pipeline.github;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "github")
public record GitHubProperties(
        App app,
        Pipelines pipelines
) {
    public record App(
            long id,
            String privateKey,
            String webhookSecret,
            long centralInstallationId
    ) {
    }

    public record Pipelines(
            String owner,
            String repo,
            String workflow,
            String ref
    ) {
    }
}
