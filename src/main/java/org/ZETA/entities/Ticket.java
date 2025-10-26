package org.ZETA.entities;

import org.ZETA.DTO.TrainSummary;
import org.springframework.data.annotation.Id;

public class Ticket {
    @Id
    private String id; // MongoDB Primary Key

    private String ticketId;
    private String user;
    private String source;
    private String destination;
    private String dateOfTravel;

    // Seat details (added for cancellation logic)
    private int row;
    private int seat;

    private TrainSummary train;

    public Ticket() {}
    // Constructor (omitted for brevity)

    // --- Primary Key Access ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // --- Seat Access ---
    public int getRow() { return row; }

    // FIX: Removed the extra 'void' keyword
    public void setRow(int row) { this.row = row; }

    public int getSeat() { return seat; }
    public void setSeat(int seat) { this.seat = seat; }

    // --- Existing Accessors ---
    public String getTicketId() { return this.ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }

    public String getUser() { return this.user; }
    public void setUser(String user) { this.user = user; }

    public String getSource() { return this.source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return this.destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDateOfTravel() { return this.dateOfTravel; }
    public void setDateOfTravel(String dateOfTravel) { this.dateOfTravel = dateOfTravel; }

    public TrainSummary getTrain() { return this.train; }
    public void setTrain(TrainSummary train) { this.train = train; }

    public String getTicketInfo() {
        return String.format("Ticket ID: %s belongs to User %s from %s to %s on %s", this.ticketId, this.user, this.source, this.destination, this.dateOfTravel);
    }
}