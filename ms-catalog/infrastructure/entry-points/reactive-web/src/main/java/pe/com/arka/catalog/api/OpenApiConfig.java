package pe.com.arka.catalog.api;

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
                title = "Arka Catalog API",
                version = "v1",
                description = "API reactiva para alta de productos y publicacion del maestro catalogo.",
                contact = @Contact(name = "Arka Backend Team")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Catalog local"),
                @Server(url = "http://localhost:8085", description = "Gateway local")
        }
)
public class OpenApiConfig {
}
