package com.javagrunt.service.pipeline.github;


import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public final class GitHubSignatureVerifier {

    private static final String HMAC_ALGO = "HmacSHA256";

    private GitHubSignatureVerifier() {
    }

    public static boolean verify(String payload, String secret, String signatureHeader) {
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            return false;
        }

        String signature = signatureHeader.substring("sha256=".length());

        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGO));
            byte[] hmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hmac) {
                sb.append(String.format("%02x", b));
            }
            String expected = sb.toString();

            if (expected.length() != signature.length()) {
                return false;
            }

            int result = 0;
            for (int i = 0; i < expected.length(); i++) {
                result |= expected.charAt(i) ^ signature.charAt(i);
            }
            return result == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
