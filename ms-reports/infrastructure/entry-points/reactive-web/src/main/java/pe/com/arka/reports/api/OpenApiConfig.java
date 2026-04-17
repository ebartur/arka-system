package pe.com.arka.reports.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Arka Reports API",
                version = "v1",
                description = "API reactiva para resumen comercial, detalle de ordenes y exportes de ventas.",
                contact = @Contact(name = "Arka Backend Team")
        )
)
public class OpenApiConfig {
}
