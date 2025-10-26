package org.ZETA.DTO;

import java.time.Duration; // For calculating and storing time difference

public class TrainSearchSummary {

    private String trainId;
    private String trainNo;
    private String travelTime; // Stored as a formatted string (e.g., "05h 30m")

    // Constructor
    public TrainSearchSummary(String trainId, String trainNo, String travelTime) {
        this.trainId = trainId;
        this.trainNo = trainNo;
        this.travelTime = travelTime;
    }

    // Getters and Setters (omitted for brevity)
    public String getTrainId() { return trainId; }
    public String getTrainNo() { return trainNo; }
    public String getTravelTime() { return travelTime; }
    // ...
}