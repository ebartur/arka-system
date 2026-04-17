package pe.com.arka.catalog.mongo.helper;

import pe.com.arka.catalog.mongo.MongoDBRepository;
import pe.com.arka.catalog.mongo.MongoRepositoryAdapter;
import pe.com.arka.catalog.mongo.ProductDocument;
import pe.com.arka.catalog.model.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Example;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdapterOperationsTest {

    @Mock
    private MongoDBRepository repository;

    @Mock
    private ObjectMapper objectMapper;

    private MongoRepositoryAdapter adapter;

    private Product entity;
    private ProductDocument document;
    private Flux<ProductDocument> documents;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new MongoRepositoryAdapter(repository, objectMapper);
        entity = Product.builder()
                .id("id-1")
                .sku("sku-1")
                .name("Product 1")
                .description("desc")
                .price(BigDecimal.TEN)
                .stock(5)
                .createdAt(Instant.parse("2026-04-02T00:00:00Z"))
                .build();
        document = ProductDocument.builder()
                .id("id-1")
                .sku("sku-1")
                .name("Product 1")
                .description("desc")
                .price(BigDecimal.TEN)
                .stock(5)
                .createdAt(Instant.parse("2026-04-02T00:00:00Z"))
                .build();
        documents = Flux.just(document);

        when(objectMapper.map(entity, ProductDocument.class)).thenReturn(document);
        when(objectMapper.mapBuilder(document, Product.ProductBuilder.class)).thenReturn(entity.toBuilder());
    }

    @Test
    void testSave() {
        when(repository.save(document)).thenReturn(Mono.just(document));

        StepVerifier.create(adapter.save(entity))
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testSaveAll() {
        when(repository.saveAll(any(Flux.class))).thenReturn(documents);

        StepVerifier.create(adapter.saveAll(Flux.just(entity)))
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testFindById() {
        when(repository.findById("key")).thenReturn(Mono.just(document));

        StepVerifier.create(adapter.findById("key"))
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testFindByExample() {
        when(repository.findAll(any(Example.class))).thenReturn(documents);

        StepVerifier.create(adapter.findByExample(entity))
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(documents);

        StepVerifier.create(adapter.findAll())
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testDeleteById() {
        when(repository.deleteById("key")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById("key"))
                .verifyComplete();
    }

    @Test
    void testFindBySku() {
        when(repository.findBySku("sku-1")).thenReturn(Mono.just(document));

        StepVerifier.create(adapter.findBySku("sku-1"))
                .expectNext(entity)
                .verifyComplete();
    }

    @Test
    void testExistsBySku() {
        when(repository.existsBySku("sku-1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsBySku("sku-1"))
                .expectNext(true)
                .verifyComplete();
        verify(repository).existsBySku("sku-1");
    }
}
