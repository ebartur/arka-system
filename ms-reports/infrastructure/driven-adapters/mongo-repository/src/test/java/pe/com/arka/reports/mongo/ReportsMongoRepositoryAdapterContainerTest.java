package pe.com.arka.reports.mongo;

import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.repository.support.ReactiveMongoRepositoryFactory;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Testcontainers(disabledWithoutDocker = true)
class ReportsMongoRepositoryAdapterContainerTest {

    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    private static MongoClient mongoClient;

    private ReportsMongoRepositoryAdapter adapter;
    private ReactiveMongoTemplate template;

    @BeforeEach
    void setUp() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create(MONGO.getReplicaSetUrl());
        }
        template = new ReactiveMongoTemplate(
                new SimpleReactiveMongoDatabaseFactory(mongoClient, "arka_reports_test")
        );
        ReportsMongoRepository repository = new ReactiveMongoRepositoryFactory(template)
                .getRepository(ReportsMongoRepository.class);
        adapter = new ReportsMongoRepositoryAdapter(repository);

        StepVerifier.create(template.dropCollection(SalesOrderProjectionDocument.class))
                .verifyComplete();
    }

    @AfterAll
    static void tearDown() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @Test
    void shouldPersistAndQuerySalesProjectionInRealMongo() {
        OrderCreatedReportEvent createdEvent = new OrderCreatedReportEvent(
                "order-container-1",
                "cust-1",
                "tester@arka.com",
                "REF-CONTAINER-1",
                new BigDecimal("950.00"),
                List.of(),
                Instant.parse("2026-04-30T10:00:00Z")
        );

        StepVerifier.create(adapter.upsertOrderCreated(createdEvent))
                .assertNext(projection -> {
                    org.assertj.core.api.Assertions.assertThat(projection.orderId()).isEqualTo("order-container-1");
                    org.assertj.core.api.Assertions.assertThat(projection.status()).isEqualTo(SalesOrderStatus.PENDING);
                    org.assertj.core.api.Assertions.assertThat(projection.totalAmount()).isEqualByComparingTo("950.00");
                })
                .verifyComplete();

        StepVerifier.create(adapter.findOrdersCreatedBetween(
                        Instant.parse("2026-04-30T00:00:00Z"),
                        Instant.parse("2026-05-01T00:00:00Z")
                ))
                .expectNextMatches(projection -> "order-container-1".equals(projection.orderId()))
                .verifyComplete();
    }

    @Test
    void shouldUpdateProjectionStatusInRealMongo() {
        OrderCreatedReportEvent createdEvent = new OrderCreatedReportEvent(
                "order-container-2",
                "cust-2",
                "tester@arka.com",
                "REF-CONTAINER-2",
                new BigDecimal("1200.00"),
                List.of(),
                Instant.parse("2026-04-30T11:00:00Z")
        );
        OrderStatusChangedReportEvent statusChangedEvent = new OrderStatusChangedReportEvent(
                "order-container-2",
                "cust-2",
                "tester@arka.com",
                "REF-CONTAINER-2",
                null,
                "CONFIRMED",
                "STOCK_RESERVED",
                Instant.parse("2026-04-30T11:01:00Z")
        );

        StepVerifier.create(adapter.upsertOrderCreated(createdEvent).then(adapter.upsertOrderStatusChanged(statusChangedEvent)))
                .assertNext(projection -> {
                    org.assertj.core.api.Assertions.assertThat(projection.orderId()).isEqualTo("order-container-2");
                    org.assertj.core.api.Assertions.assertThat(projection.status()).isEqualTo(SalesOrderStatus.CONFIRMED);
                    org.assertj.core.api.Assertions.assertThat(projection.statusReason()).isEqualTo("STOCK_RESERVED");
                    org.assertj.core.api.Assertions.assertThat(projection.totalAmount()).isEqualByComparingTo("1200.00");
                })
                .verifyComplete();

        StepVerifier.create(adapter.findOrdersCreatedBetweenAndStatus(
                        Instant.parse("2026-04-30T00:00:00Z"),
                        Instant.parse("2026-05-01T00:00:00Z"),
                        SalesOrderStatus.CONFIRMED
                ))
                .expectNextMatches(projection -> "order-container-2".equals(projection.orderId()))
                .verifyComplete();
    }
}
