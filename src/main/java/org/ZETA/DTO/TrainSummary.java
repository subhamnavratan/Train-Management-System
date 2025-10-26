package org.ZETA.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TrainSummary {

    private String trainId;

    private String trainNo;

    // Constructors
    public TrainSummary() {}
    public TrainSummary(String trainId, String trainNo) {
        this.trainId = trainId;
        this.trainNo = trainNo;
    }

    public String getTrainNo() {
        return trainNo;
    }

    public void setTrainNo(String trainNo) {
        this.trainNo = trainNo;
    }

    public String getTrainId() {
        return trainId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }
}
