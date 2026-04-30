package pe.com.arka.catalog.config;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import pe.com.arka.catalog.model.product.gateways.ProductRegistrationGateway;
import pe.com.arka.catalog.model.product.gateways.ProductRepository;
import pe.com.arka.catalog.usecase.product.RegisterProductUseCase;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UseCasesConfigTest {

    @Test
    void testUseCaseBeansExist() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(TestConfig.class)) {
            assertTrue(context.containsBean("registerProductUseCase"), "RegisterProductUseCase bean was not found");
            assertTrue(context.getBean(RegisterProductUseCase.class) instanceof RegisterProductUseCase);
        }
    }

    @Configuration
    @Import(UseCasesConfig.class)
    static class TestConfig {

        @Bean
        public ProductRepository productRepository() {
            return Mockito.mock(ProductRepository.class);
        }

        @Bean
        public ProductRegistrationGateway productRegistrationGateway() {
            return Mockito.mock(ProductRegistrationGateway.class);
        }
    }
}
