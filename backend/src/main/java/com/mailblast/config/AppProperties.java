package com.mailblast.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly-typed configuration properties bound from application*.yml.
 * Auto-discovered via @ConfigurationPropertiesScan on MailBlastApplication.
 *
 * All values are prefixed with "app." in YAML.
 */
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Encryption encryption = new Encryption();
    private Google google = new Google();
    private Gmail gmail = new Gmail();
    private Groq groq = new Groq();
    private String frontendUrl;
    private String backendUrl = "http://localhost:8080";

    @Data
    public static class Google {
        private String clientId;
    }

    @Data
    public static class Jwt {
        /** HS256 signing secret — minimum 32 chars */
        private String secret;
        /** Access token TTL in milliseconds (default: 1 hour) */
        private long accessTokenExpiry = 3_600_000L;
        /** Refresh token TTL in milliseconds (default: 7 days) */
        private long refreshTokenExpiry = 604_800_000L;
    }

    @Data
    public static class Encryption {
        /** AES-256 key — must be exactly 32 characters */
        private String key;
    }

    @Data
    public static class Gmail {
        private String clientId;
        private String clientSecret;
        private String redirectUri;
    }

    @Data
    public static class Groq {
        private String apiKey;
    }
}
