package org.ZETA.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;
@Document(collection = "trains")
public class Train {

    // Primary Key field - MUST have getter/setter for Spring Data to work correctly
    @Id
    private String id;
    @Indexed(unique = true)
    private String trainId; // Business ID
    private String trainNo;

    private List<String> stations;
    private Map<String, String> stationTimes;
    private List<List<Integer>> seats;

    public Train() {
    }

    public Train(String trainId, String trainNo, List<List<Integer>> seats, Map<String, String> stationTimes, List<String> stations) {
        this.trainId = trainId;
        this.trainNo = trainNo;
        this.seats = seats;
        this.stationTimes = stationTimes;
        this.stations = stations;
    }

    // --- MISSING GETTER/SETTER for @Id FIELD ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // --------------------------------------------

    public List<String> getStations() {
        return this.stations;
    }

    public List<List<Integer>> getSeats() {
        return this.seats;
    }

    public void setSeats(List<List<Integer>> seats) {
        this.seats = seats;
    }

    public String getTrainId() {
        return this.trainId;
    }

    public Map<String, String> getStationTimes() {
        return this.stationTimes;
    }

    public String getTrainNo() {
        return this.trainNo;
    }

    public void setTrainNo(String trainNo) {
        this.trainNo = trainNo;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public void setStationTimes(Map<String, String> stationTimes) {
        this.stationTimes = stationTimes;
    }

    public void setStations(List<String> stations) {
        this.stations = stations;
    }

    public String getTrainInfo() {
        return String.format("Train ID: %s Train No: %s", this.trainId, this.trainNo);
    }
}