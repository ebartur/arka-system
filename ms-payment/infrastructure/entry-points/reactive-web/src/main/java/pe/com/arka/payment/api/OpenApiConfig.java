package pe.com.arka.payment.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Payment API",
                version = "v1",
                description = "API reactiva para cobros, reembolsos y consulta del estado de pago.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
