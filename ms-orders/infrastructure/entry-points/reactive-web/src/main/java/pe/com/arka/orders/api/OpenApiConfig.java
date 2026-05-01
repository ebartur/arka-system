package pe.com.arka.orders.api;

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
                title = "Arka Orders API",
                version = "v1",
                description = "API reactiva para checkout, historial y callbacks internos de ordenes.",
                contact = @Contact(name = "Arka Backend Team")
        ),
        servers = {
                @Server(url = "http://localhost:8081", description = "Orders local"),
                @Server(url = "http://localhost:8085", description = "Gateway local")
        }
)
public class OpenApiConfig {
}
