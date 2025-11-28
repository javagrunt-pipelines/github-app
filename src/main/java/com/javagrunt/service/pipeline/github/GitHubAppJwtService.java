package com.javagrunt.service.pipeline.github;


import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Component
public class GitHubAppJwtService {

    private final GitHubProperties properties;
    private final RSAPrivateKey privateKey;

    public GitHubAppJwtService(GitHubProperties properties) {
        this.properties = properties;
        this.privateKey = loadPrivateKey(properties.app().privateKey());
    }

    public String createAppJwt() {
        long appId = properties.app().id();
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(8 * 60); // < 10 minutes per GitHub spec

        Algorithm algorithm = Algorithm.RSA256(null, privateKey);
        return JWT.create()
                .withIssuer(String.valueOf(appId))
                .withIssuedAt(Date.from(now.minusSeconds(60))) // small skew
                .withExpiresAt(Date.from(exp))
                .sign(algorithm);
    }

    private RSAPrivateKey loadPrivateKey(String pem) {
        try {
            String sanitized = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(sanitized);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load GitHub App private key", e);
        }
    }
}