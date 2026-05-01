package pe.com.arka.catalog.mongo;

import lombok.RequiredArgsConstructor;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import pe.com.arka.catalog.model.events.ProductRegisteredEvent;
import pe.com.arka.catalog.model.product.Product;
import pe.com.arka.catalog.model.product.gateways.ProductRegistrationGateway;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MongoProductRegistrationGateway implements ProductRegistrationGateway {

    private static final String AGGREGATE_TYPE = "PRODUCT";

    private final MongoDBRepository productRepository;
    private final CatalogOutboxMongoRepository outboxRepository;
    private final ObjectMapper mapper;
    private final tools.jackson.databind.ObjectMapper jacksonObjectMapper;
    private final TransactionalOperator transactionalOperator;

    @Value("${adapters.kafka.producer.topic:catalog.product-registered.v1}")
    private String topicName;

    @Override
    public Mono<Product> saveProductAndQueueEvent(Product product, ProductRegisteredEvent event) {
        ProductDocument document = mapper.map(product, ProductDocument.class);
        Instant occurredAt = product.getCreatedAt();

        return Mono.fromCallable(() -> jacksonObjectMapper.writeValueAsString(event))
                .flatMap(payload -> productRepository.save(document)
                        .flatMap(saved -> outboxRepository.save(CatalogOutboxEventDocument.pending(
                                UUID.randomUUID().toString(),
                                AGGREGATE_TYPE,
                                saved.getId(),
                                topicName,
                                payload,
                                occurredAt
                        )).thenReturn(saved)))
                .as(transactionalOperator::transactional)
                .map(saved -> mapper.mapBuilder(saved, Product.ProductBuilder.class).build());
    }
}
