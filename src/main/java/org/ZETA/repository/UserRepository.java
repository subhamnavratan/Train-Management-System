package org.ZETA.repository;

import org.ZETA.entities.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // FIX: Returns Optional for safe null/not-found handling
    Optional<User> findByUserId(String userId);
}