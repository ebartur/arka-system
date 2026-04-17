package pe.com.arka.reports.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Configuration
@EnableReactiveMongoRepositories(basePackages = "pe.com.arka.reports.mongo")
public class ReportsMongoConfig {

    @Bean
    @Primary
    public MongoClient reportsMongoClient(
            @Value("${spring.data.mongodb.uri:${MONGO_URI:mongodb://localhost:27017/arka_reports?replicaSet=rs0}}")
            String mongoUri
    ) {
        return MongoClients.create(new ConnectionString(mongoUri));
    }

    @Bean
    @Primary
    public ReactiveMongoDatabaseFactory reportsMongoDatabaseFactory(
            MongoClient mongoClient,
            @Value("${spring.data.mongodb.database:${MONGO_DATABASE:arka_reports}}")
            String database
    ) {
        return new SimpleReactiveMongoDatabaseFactory(mongoClient, database);
    }

    @Bean
    @Primary
    public ReactiveMongoTemplate reactiveMongoTemplate(ReactiveMongoDatabaseFactory databaseFactory) {
        return new ReactiveMongoTemplate(databaseFactory);
    }
}
