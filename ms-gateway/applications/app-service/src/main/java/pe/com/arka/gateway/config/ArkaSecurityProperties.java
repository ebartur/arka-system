package pe.com.arka.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "arka.security")
public record ArkaSecurityProperties(List<String> allowedDomains) {}