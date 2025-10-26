package org.ZETA.service;

import org.ZETA.entities.Train;
import org.ZETA.repository.TrainRepository;
import org.ZETA.service.exceptions.TrainNotFoundException;
import org.ZETA.DTO.TrainSearchSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalTime;
import java.time.Duration;

@Service
public class TrainService {

    private final TrainRepository trainRepository;

    @Autowired
    public TrainService(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    // ---------------- ADD TRAIN ----------------
    public Train addTrain(Train train) {
        System.out.println("Attempting to add new train: " + train.getTrainNo());
        try {
            Train savedTrain = trainRepository.save(train);
            System.out.println("✅ Train added successfully with ID: " + savedTrain.getId());
            return savedTrain;
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // Catches error when unique trainId already exists
            System.err.println("❌ Error: Train ID already exists: " + train.getTrainId());
            throw new RuntimeException("Train ID already exists: " + train.getTrainId());
        }
    }

    // ---------------- DELETE TRAIN ----------------
    @Transactional
    public boolean deleteTrain(String businessTrainId) {
        // Uses the business ID for lookup and deletion
        Optional<Train> trainOptional = trainRepository.findByTrainId(businessTrainId);

        if (trainOptional.isEmpty()) {
            System.out.println("❌ Train not found for deletion: " + businessTrainId);
            return false;
        }

        trainRepository.delete(trainOptional.get());

        System.out.println("✅ Train deleted successfully: " + businessTrainId);
        return true;
    }

    // NOTE: This method should be called from the main @Transactional service method
// (your cancelBooking method) or be marked @Transactional itself.
    public void revertSeatAvailability(String trainId, int row, int seat) {
        // 1. Get the Train
        Train train = getTrainById(trainId); // Assumes this method throws if not found

        // 2. Modify the seat list
        List<List<Integer>> seats = train.getSeats();

        // Perform bounds checking (essential for safety)
        if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
            seats.get(row).set(seat, 0); // Set seat to available (0)

            // 3. Persist the change
            // We call the repository's save method to ensure the entire updated entity is persisted.
            // This replaces the old record with the new one containing the updated seats array.
            trainRepository.save(train);

        } else {
            throw new RuntimeException("Invalid row/seat index for train: " + trainId);
        }
    }

    // ---------------- UPDATE TRAIN ----------------
    public Train updateTrain(String businessTrainId, Train updatedTrain) {
        // Uses the business ID for lookup
        return trainRepository.findByTrainId(businessTrainId)
                .map(existing -> {
                    // Update mutable fields, including train number
                    existing.setTrainNo(updatedTrain.getTrainNo());
                    existing.setStations(updatedTrain.getStations());
                    existing.setStationTimes(updatedTrain.getStationTimes());
                    existing.setSeats(updatedTrain.getSeats());

                    System.out.println("✅ Train updated successfully: " + businessTrainId);
                    return trainRepository.save(existing);
                })
                .orElseThrow(() -> new TrainNotFoundException(businessTrainId));
    }

    // ---------------- GET TRAIN BY ID ----------------
    public Train getTrainById(String businessTrainId) {
        // Uses the business ID for lookup
        return trainRepository.findByTrainId(businessTrainId)
                .orElseThrow(() -> new TrainNotFoundException(businessTrainId));
    }


    // ---------------- SEARCH TRAINS ----------------
    // Returns List of TrainSearchSummary DTOs
    public List<TrainSearchSummary> searchTrains(String source, String destination) {
        System.out.println("Searching trains from " + source + " to " + destination);

        List<Train> trainsWithSource = trainRepository.findByStationsContaining(source);

        List<TrainSearchSummary> matchingSummaries = trainsWithSource.stream()
                .filter(train -> {
                    List<String> stations = train.getStations();
                    int sourceIndex = stations.indexOf(source);
                    int destIndex = stations.indexOf(destination);
                    // Filter: Route must be valid (source appears before destination)
                    return sourceIndex != -1 && destIndex != -1 && sourceIndex < destIndex;
                })
                .map(train -> {
                    // Map valid trains to the summary DTO, calculating time
                    Map<String, String> times = train.getStationTimes();

                    String sourceTimeStr = times.get(source);
                    String destinationTimeStr = times.get(destination);

                    Duration duration = calculateTravelTime(sourceTimeStr, destinationTimeStr);
                    String formattedTime = formatDuration(duration);

                    return new TrainSearchSummary(
                            train.getTrainId(),
                            train.getTrainNo(),
                            formattedTime
                    );
                })
                .collect(Collectors.toList());

        System.out.println("Found " + matchingSummaries.size() + " train(s).");
        return matchingSummaries;
    }

    // ---------------- FETCH SEATS ----------------
    public List<List<Integer>> fetchSeats(String businessTrainId) {
        Train train = getTrainById(businessTrainId);
        return train.getSeats();
    }


    // ---------------- TIME CALCULATION HELPERS ----------------

    private Duration calculateTravelTime(String startTimeStr, String endTimeStr) {
        try {
            LocalTime startTime = LocalTime.parse(startTimeStr);
            LocalTime endTime = LocalTime.parse(endTimeStr);

            // Handle case where arrival is the next day
            if (endTime.isBefore(startTime)) {
                Duration durationUntilMidnight = Duration.between(startTime, LocalTime.MAX).plusSeconds(1);
                Duration durationAfterMidnight = Duration.between(LocalTime.MIDNIGHT, endTime);
                return durationUntilMidnight.plus(durationAfterMidnight);
            }
            return Duration.between(startTime, endTime);
        } catch (Exception e) {
            System.err.println("Error parsing time string for travel calculation.");
            return Duration.ZERO;
        }
    }

    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%02dh %02dm", hours, minutes);
    }
}