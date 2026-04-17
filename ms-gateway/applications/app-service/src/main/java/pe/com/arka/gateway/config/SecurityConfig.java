package pe.com.arka.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain security(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers("/actuator/**").permitAll()

                        .pathMatchers("/api/v1/inventory/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_WAREHOUSE_MANAGER")

                        .pathMatchers("/api/v1/orders/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_CUSTOMER")

                        .pathMatchers("/api/v1/payment/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_CUSTOMER")

                        .pathMatchers("/api/v1/cart/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_CUSTOMER")

                        .pathMatchers("/api/v1/catalog/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_WAREHOUSE_MANAGER")

                        .pathMatchers("/api/v1/reports/**")
                        .hasAnyRole("ARKA_ADMIN", "ARKA_WAREHOUSE_MANAGER")

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(o -> o
                        .jwt(j -> j.jwtAuthenticationConverter(jwtAuthConverter()))
                )
                .build();
    }

    /**
     * Converter requerido por Spring Security (Boot 4):
     * Jwt -> Mono<AbstractAuthenticationToken>
     * Usa claim plano "roles" y filtra solo ARKA_*
     */
    private Converter<Jwt, Mono<? extends AbstractAuthenticationToken>> jwtAuthConverter() {
        return jwt -> {
            List<String> roles = jwt.getClaimAsStringList("roles");
            var authorities = new ArrayList<SimpleGrantedAuthority>();

            if (roles != null) {
                roles.stream()
                        .filter(r -> r != null && r.startsWith("ARKA_"))
                        .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
            }

            return Mono.just(new JwtAuthenticationToken(jwt, authorities, jwt.getClaimAsString("preferred_username")));
        };
    }
}
