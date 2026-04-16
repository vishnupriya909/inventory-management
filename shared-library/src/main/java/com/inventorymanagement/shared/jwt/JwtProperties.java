package com.inventorymanagement.shared.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** Base64-encoded HMAC-SHA256 secret key (minimum 256 bits / 32 bytes) */
    private String secret;

    /** Access token expiration in milliseconds (default: 24 hours) */
    private long expiration = 86_400_000L;

    /** Refresh token expiration in milliseconds (default: 7 days) */
    private long refreshExpiration = 604_800_000L;
}
