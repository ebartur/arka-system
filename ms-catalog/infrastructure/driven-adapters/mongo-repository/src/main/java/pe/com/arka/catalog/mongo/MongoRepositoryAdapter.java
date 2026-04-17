package pe.com.arka.catalog.mongo;

import pe.com.arka.catalog.model.product.Product;
import pe.com.arka.catalog.model.product.gateways.ProductRepository;
import pe.com.arka.catalog.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class MongoRepositoryAdapter extends AdapterOperations<Product, ProductDocument, String, MongoDBRepository>
        implements ProductRepository {

    public MongoRepositoryAdapter(MongoDBRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.mapBuilder(d, Product.ProductBuilder.class).build());
    }

    @Override
    public Mono<Product> findBySku(String sku) {
        return doQuery(repository.findBySku(sku));
    }

    @Override
    public Mono<Boolean> existsBySku(String sku) {
        return repository.existsBySku(sku);
    }

    @Override
    public Flux<Product> findAll() {
        return super.findAll();
    }
}
