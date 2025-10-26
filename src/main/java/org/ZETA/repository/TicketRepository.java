package org.ZETA.repository;

import org.ZETA.entities.Ticket;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends MongoRepository<Ticket, String> {

    List<Ticket> findByUser(String user);

    // Method for cancellation logic (delete by business ID)
    void deleteByTicketId(String ticketId);
}