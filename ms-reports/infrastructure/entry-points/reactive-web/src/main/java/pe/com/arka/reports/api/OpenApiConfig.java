package pe.com.arka.reports.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Reports API",
                version = "v1",
                description = "API reactiva para resumen comercial, detalle de ordenes y exportes de ventas.",
                contact = @Contact(name = "Arka Backend Team")
        ),
        servers = {
                @Server(url = "http://localhost:8094", description = "Reports local"),
                @Server(url = "http://localhost:8085", description = "Gateway local")
        }
)
public class OpenApiConfig {
}
