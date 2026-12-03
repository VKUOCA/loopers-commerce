package com.loopers.support.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

@ConfigurationProperties(prefix = "zaone")
public record ZaoneProperties(
    String corsAllowedOrigins,
    String publicBaseUrl,
    boolean cookieSecure,
    Guest guest,
    Storage storage,
    Sample sample,
    Ai ai
) {
    public record Guest(String secret, int ttlDays) {
    }

    public record Storage(String type, String localDir, String s3Bucket, String s3Region) {
        public boolean isLocal() {
            return "local".equalsIgnoreCase(type);
        }
    }

    public record Sample(String imageBaseUrl) {
    }

    public record Ai(boolean enabled, String baseUrl, String internalToken,
                     int connectTimeoutSeconds, int readTimeoutSeconds, int rateLimitPerHour) {
    }

    public List<String> corsOrigins() {
        return Arrays.stream(corsAllowedOrigins.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();
    }
}
