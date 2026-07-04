package com.smarterp.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Type-safe binding for smarterp.security.jwt.* in application.yml.
 *
 * @param secret       Base64-encoded signing key (>= 256 bits for HS256)
 * @param expirationMs access-token lifetime in milliseconds
 * @param issuer       token "iss" claim
 */
@ConfigurationProperties(prefix = "smarterp.security.jwt")
public record JwtProperties(
        String secret,
        long expirationMs,
        String issuer
) {
}
