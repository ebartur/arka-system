package pe.com.arka.inventory.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Inventory API",
                version = "v1",
                description = "API reactiva para ajustes de stock y operaciones internas de inventario.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
