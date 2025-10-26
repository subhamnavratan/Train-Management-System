package org.ZETA.repository;

import org.ZETA.entities.Train;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRepository extends MongoRepository<Train, String> {

    // Existing: Finds all trains stopping at the given station.
    List<Train> findByStationsContaining(String station);

    // REQUIRED: Find train by its business ID (Used by update, get, fetchSeats)
    Optional<Train> findByTrainId(String trainId);

    // REQUIRED: Method to delete the train using its business ID (Used by deleteTrain)
    void deleteByTrainId(String trainId);
}