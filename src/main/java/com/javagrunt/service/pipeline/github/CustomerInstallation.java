package com.javagrunt.service.pipeline.github;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@RedisHash("customerInstallation")
public class CustomerInstallation {

    @Id
    private String id; // internal Redis key

    @Indexed
    private Long installationId; // GitHub installation ID

    @Indexed
    private String accountLogin; // org/user login, e.g. "acme-corp"

    private boolean active = true;

    private String notes;

    protected CustomerInstallation() {
        // for serialization
    }

    public CustomerInstallation(Long installationId, String accountLogin) {
        this.installationId = installationId;
        this.accountLogin = accountLogin;
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public Long getInstallationId() {
        return installationId;
    }

    public void setInstallationId(Long installationId) {
        this.installationId = installationId;
    }

    public String getAccountLogin() {
        return accountLogin;
    }

    public void setAccountLogin(String accountLogin) {
        this.accountLogin = accountLogin;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

