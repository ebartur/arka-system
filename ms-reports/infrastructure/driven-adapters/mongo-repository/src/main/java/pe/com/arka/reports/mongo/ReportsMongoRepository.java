package pe.com.arka.reports.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Query;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import reactor.core.publisher.Flux;

import java.time.Instant;

public interface ReportsMongoRepository extends ReactiveMongoRepository<SalesOrderProjectionDocument, String> {

    @Query(value = "{ 'createdAt': { $gte: ?0, $lt: ?1 } }", sort = "{ 'createdAt': -1 }")
    Flux<SalesOrderProjectionDocument> findAllByCreatedAtBetweenOrderByCreatedAtDesc(
            Instant fromInclusive,
            Instant toExclusive
    );

    @Query(value = "{ 'createdAt': { $gte: ?0, $lt: ?1 }, 'status': ?2 }", sort = "{ 'createdAt': -1 }")
    Flux<SalesOrderProjectionDocument> findAllByCreatedAtBetweenAndStatusOrderByCreatedAtDesc(
            Instant fromInclusive,
            Instant toExclusive,
            SalesOrderStatus status
    );
}
