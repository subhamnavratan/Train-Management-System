package org.ZETA.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookSeatRequest {

    @NotBlank(message = "Train ID is required")
    private String trainId;

    @NotBlank(message = "User ID is required")
    private String userId;

    // NEW FIELDS
    @NotBlank(message = "Source station is required")
    private String source;

    @NotBlank(message = "Destination station is required")
    private String destination;

    @NotBlank(message = "Date of travel is required")
    private String dateOfTravel;

    @Min(value = 0, message = "Row cannot be negative")
    private int row;

    @Min(value = 0, message = "Seat cannot be negative")
    private int seat;

    // Getters and setters
    public String getTrainId() { return trainId; }
    public void setTrainId(String trainId) { this.trainId = trainId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    // NEW GETTERS/SETTERS
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDateOfTravel() { return dateOfTravel; }
    public void setDateOfTravel(String dateOfTravel) { this.dateOfTravel = dateOfTravel; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getSeat() { return seat; }
    public void setSeat(int seat) { this.seat = seat; }
}
