package pe.com.arka.cart.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Cart API",
                version = "v1",
                description = "API reactiva para carrito, abandono y eventos de recuperacion comercial.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
