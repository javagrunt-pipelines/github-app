package com.javagrunt.service.pipeline.github;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CustomerInstallationRepository
        extends CrudRepository<CustomerInstallation, String> {

    Optional<CustomerInstallation> findByInstallationIdAndActiveTrue(Long installationId);

    Optional<CustomerInstallation> findByAccountLoginAndActiveTrue(String accountLogin);
}
