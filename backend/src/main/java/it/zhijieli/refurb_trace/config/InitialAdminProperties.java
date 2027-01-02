package it.zhijieli.refurb_trace.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.initial-admin")
public record InitialAdminProperties(
        String firstName,
        String lastName,
        String email,
        String password
) {
}
