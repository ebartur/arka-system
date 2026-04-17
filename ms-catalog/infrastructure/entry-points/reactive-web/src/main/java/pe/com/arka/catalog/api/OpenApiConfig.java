package pe.com.arka.catalog.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Catalog API",
                version = "v1",
                description = "API reactiva para alta de productos y publicacion del maestro catalogo.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
