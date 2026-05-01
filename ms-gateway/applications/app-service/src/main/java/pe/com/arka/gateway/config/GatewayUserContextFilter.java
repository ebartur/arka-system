package pe.com.arka.gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class GatewayUserContextFilter {

    @Bean
    GlobalFilter allowlistAndHeaders(ArkaSecurityProperties props) {
        List<String> allowed = props.allowedDomains() == null ? List.of() : props.allowedDomains();

        return (exchange, chain) -> exchange.getPrincipal()
                .cast(Authentication.class)
                .flatMap(auth -> {
                    Jwt jwt = extractJwt(auth);
                    if (jwt == null) return chain.filter(exchange);

                    String email = jwt.getClaimAsString("email");
                    String userId = jwt.getSubject();
                    List<String> roles = jwt.getClaimAsStringList("roles");

                    // PRO: Domain allowlist B2B
                    if (email != null && !allowed.isEmpty()) {
                        String domain = email.contains("@") ? email.substring(email.indexOf('@') + 1) : "";
                        boolean ok = allowed.stream().anyMatch(d -> d.equalsIgnoreCase(domain));
                        if (!ok) {
                            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                            return exchange.getResponse().setComplete();
                        }
                    }

                    // Headers para microservicios agnósticos
                    String rolesHeader = roles == null ? "" : roles.stream()
                            .filter(r -> r != null && r.startsWith("ARKA_"))
                            .collect(Collectors.joining(","));

                    ServerWebExchange mutated = exchange.mutate()
                            .request(r -> r.headers(h -> {
                                if (email != null) h.set("X-User-Email", email);
                                if (userId != null) h.set("X-User-Id", userId);
                                h.set("X-User-Roles", rolesHeader);
                            }))
                            .build();

                    return chain.filter(mutated);
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    private Jwt extractJwt(Authentication auth) {
        return (auth instanceof JwtAuthenticationToken t) ? t.getToken() : null;
    }
}
