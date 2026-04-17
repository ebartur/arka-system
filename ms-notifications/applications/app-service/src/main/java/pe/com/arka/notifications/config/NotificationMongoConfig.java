package pe.com.arka.notifications.config;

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
@EnableReactiveMongoRepositories(basePackages = "pe.com.arka.notifications.mongo")
public class NotificationMongoConfig {

    @Bean
    @Primary
    public MongoClient notificationMongoClient(
            @Value("${spring.data.mongodb.uri:${MONGO_URI:mongodb://localhost:27017/arka_notifications?replicaSet=rs0}}")
            String mongoUri
    ) {
        return MongoClients.create(new ConnectionString(mongoUri));
    }

    @Bean
    @Primary
    public ReactiveMongoDatabaseFactory notificationMongoDatabaseFactory(
            MongoClient mongoClient,
            @Value("${spring.data.mongodb.database:${MONGO_DATABASE:arka_notifications}}")
            String database
    ) {
        return new SimpleReactiveMongoDatabaseFactory(mongoClient, database);
    }

    @Bean
    @Primary
    public ReactiveMongoTemplate reactiveMongoTemplate(
            ReactiveMongoDatabaseFactory databaseFactory
    ) {
        return new ReactiveMongoTemplate(databaseFactory);
    }
}
