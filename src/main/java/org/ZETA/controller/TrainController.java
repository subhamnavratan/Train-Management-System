package org.ZETA.controller;

import org.ZETA.DTO.TrainSearchSummary;
import org.ZETA.entities.Train;
import org.ZETA.service.TrainService;
import org.ZETA.service.exceptions.TrainNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trains")
public class TrainController {

    @Autowired
    private TrainService trainService;

    // ---------------- ADD TRAIN ----------------
    /**
     * POST /api/trains/add
     * Requires authentication.
     */
    @PostMapping("/add")
    public ResponseEntity<Train> addTrain(@RequestBody Train train) {
        Train addedTrain = trainService.addTrain(train);
        return ResponseEntity.ok(addedTrain);
    }

    // ---------------- DELETE TRAIN ----------------
    /**
     * DELETE /api/trains/delete/{trainId}
     * Requires authentication.
     */
    @DeleteMapping("/delete/{trainId}")
    public ResponseEntity<?> deleteTrain(@PathVariable String trainId) {
        boolean deleted = trainService.deleteTrain(trainId);
        if (deleted)
            return ResponseEntity.ok(Map.of("message", "Train deleted successfully."));
        else
            // TrainService.deleteTrain returns false if not found, resulting in a 400 Bad Request
            return ResponseEntity.badRequest().body(Map.of("error", "Train not found."));
    }

    // ---------------- UPDATE TRAIN ----------------
    /**
     * PUT /api/trains/update/{trainId}
     * Requires authentication. Throws TrainNotFoundException if ID is invalid.
     */
    @PutMapping("/update/{trainId}")
    public ResponseEntity<Train> updateTrain(@PathVariable String trainId, @RequestBody Train updatedTrain) {
        Train train = trainService.updateTrain(trainId, updatedTrain);
        return ResponseEntity.ok(train);
    }


    // ---------------- SEARCH TRAINS (IMPROVED) ----------------
    @GetMapping("/search")
    public ResponseEntity<?> searchTrains(@RequestParam String source, @RequestParam String destination) {

        // Return type is now List<TrainSearchSummary>
        List<TrainSearchSummary> trains = trainService.searchTrains(source, destination);

        if (trains.isEmpty())
            // Return 200 OK with a message map if no trains are found.
            return ResponseEntity.ok(Map.of("message", "No trains found between given stations."));
        else
            // Return the list of summary objects
            return ResponseEntity.ok(trains);
    }

    // ---------------- FETCH SEATS ----------------
    /**
     * GET /api/trains/{trainId}/seats
     * Publicly accessible. Throws TrainNotFoundException if ID is invalid.
     */
    @GetMapping("/{trainId}/seats")
    public ResponseEntity<List<List<Integer>>> fetchSeats(@PathVariable String trainId) {
        return ResponseEntity.ok(trainService.fetchSeats(trainId));
    }

    // ---------------- EXCEPTION HANDLERS ----------------

    /**
     * Handles TrainNotFoundException thrown by the service layer (e.g., during update, fetchSeats).
     * Maps the business error to an HTTP 404 Not Found response.
     */
    @ExceptionHandler(TrainNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTrainNotFoundException(TrainNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }
}


