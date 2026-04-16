package com.inventorymanagement.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import com.inventorymanagement.shared.jwt.JwtProperties;

/**
 * Auto-configuration entry point for the shared library.
 * This ensures JwtUtil, GlobalExceptionHandler, and all shared beans
 * are automatically picked up by every service that includes shared-library
 * as a dependency — no manual @Import needed.
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.inventorymanagement.shared")
@EnableConfigurationProperties(JwtProperties.class)
public class SharedLibraryAutoConfiguration {
    @Bean
    @ConditionalOnClass(OpenAPI.class)
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI inventoryOpenAPI(
            @Value("${spring.application.name:inventory-service}") String appName,
            @Value("${spring.application.version:1.0.0}") String appVersion) {
        return new OpenAPI()
                .info(new Info()
                        .title(appName + " API")
                        .description("OpenAPI documentation for " + appName)
                        .version(appVersion)
                        .contact(new Contact()
                                .name("Inventory Management Team")
                                .email("admin@inventorymanagement.local")));
    }
}
