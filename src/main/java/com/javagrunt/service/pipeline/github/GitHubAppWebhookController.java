package com.javagrunt.service.pipeline.github;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/webhook/github")
public class GitHubAppWebhookController {

    private final GitHubProperties properties;
    private final CustomerInstallationRepository installationRepo;
    private final GitHubPipelineService pipelineService;
    private final ObjectMapper objectMapper;

    public GitHubAppWebhookController(GitHubProperties properties,
                                      CustomerInstallationRepository installationRepo,
                                      GitHubPipelineService pipelineService,
                                      ObjectMapper objectMapper) {
        this.properties = properties;
        this.installationRepo = installationRepo;
        this.pipelineService = pipelineService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestHeader("X-GitHub-Event") String event,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signatureHeader,
            @RequestBody String payload) {

        if (!GitHubSignatureVerifier.verify(payload, properties.app().webhookSecret(), signatureHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }

        try {
            JsonNode root = objectMapper.readTree(payload);

            Long installationId = root.path("installation").path("id").asLong(0);

            switch (event) {
                case "installation" -> handleInstallationEvent(root);
                case "create" -> handleCreateEvent(root, installationId);
                case "push" -> handlePushEvent(root, installationId);
                default -> {
                    // ignore others for now
                }
            }

            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook");
        }
    }

    private void handleInstallationEvent(JsonNode root) {
        String action = root.path("action").asText();
        JsonNode instNode = root.path("installation");
        long installationId = instNode.path("id").asLong();
        String accountLogin = instNode.path("account").path("login").asText();

        switch (action) {
            case "created" -> {
                var existing = installationRepo
                        .findByInstallationIdAndActiveTrue(installationId)
                        .orElse(new CustomerInstallation(installationId, accountLogin));
                existing.setActive(true);
                installationRepo.save(existing);
            }
            case "deleted" -> {
                installationRepo.findByInstallationIdAndActiveTrue(installationId)
                        .ifPresent(inst -> {
                            inst.setActive(false);
                            installationRepo.save(inst);
                        });
            }
            default -> {
                // can handle repo add/remove here later
            }
        }
    }

    private void handleCreateEvent(JsonNode root, Long installationId) {
        if (!isActiveCustomer(installationId)) {
            return;
        }

        String refType = root.path("ref_type").asText();
        String ref = root.path("ref").asText();
        JsonNode repoNode = root.path("repository");
        String accountLogin = repoNode.path("owner").path("login").asText();
        String repoName = repoNode.path("name").asText();

        if ("tag".equals(refType)) {
            String fullRepo = accountLogin + "/" + repoName;
            pipelineService.triggerPipelineForTag(fullRepo, ref);
        }
    }

    private void handlePushEvent(JsonNode root, Long installationId) {
        if (!isActiveCustomer(installationId)) {
            return;
        }

        String ref = root.path("ref").asText(); // e.g. refs/tags/v1.0.0
        JsonNode repoNode = root.path("repository");
        String accountLogin = repoNode.path("owner").path("login").asText();
        String repoName = repoNode.path("name").asText();

        if (ref != null && ref.startsWith("refs/tags/")) {
            String tag = ref.substring("refs/tags/".length());
            String fullRepo = accountLogin + "/" + repoName;
            pipelineService.triggerPipelineForTag(fullRepo, tag);
        }
    }

    private boolean isActiveCustomer(Long installationId) {
        return installationId != null &&
                installationRepo.findByInstallationIdAndActiveTrue(installationId).isPresent();
    }
}
