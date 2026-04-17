package pe.com.arka.orders.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Orders API",
                version = "v1",
                description = "API reactiva para checkout, historial y callbacks internos de ordenes.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
