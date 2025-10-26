package org.ZETA.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import jakarta.annotation.PostConstruct;// Use jakarta.annotation.PostConstruct if on Spring Boot 3+

// Use jakarta.annotation.PostConstruct if on Spring Boot 3+
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;

@Configuration
public class MongoDBIndexConfig {

    private final MongoTemplate mongoTemplate;

    @Autowired
    public MongoDBIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // This method runs after the application context is fully loaded.
    @PostConstruct
    public void ensureUniqueIndex() {
        // Ensure that the collection is clean of duplicates before trying to create the unique index.
        // This query finds documents where the trainId is not unique.
        // This step is primarily defensive. You MUST perform the manual cleanup first.

        try {
            // 1. Drop any existing non-unique index on 'trainId'
            mongoTemplate.indexOps("trains").dropIndex("trainId_1");
        } catch (Exception e) {
            // Index might not exist, ignore error.
        }

        // 2. Explicitly define and create the UNIQUE index on the 'trainId' field
        Index index = new Index().on("trainId", Sort.Direction.ASC).unique();
        mongoTemplate.indexOps("trains").ensureIndex(index);

        System.out.println("✅ MongoDB Index: Ensured 'trainId' is unique in 'trains' collection.");
    }
}