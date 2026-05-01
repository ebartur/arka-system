package pe.com.arka.catalog.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface CatalogOutboxMongoRepository extends ReactiveMongoRepository<CatalogOutboxEventDocument, String> {
}
