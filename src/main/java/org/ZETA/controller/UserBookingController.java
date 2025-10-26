package org.ZETA.controller;

import jakarta.validation.Valid;
import org.ZETA.DTO.BookSeatRequest;
import org.ZETA.entities.Ticket;
import org.ZETA.entities.User;
import org.ZETA.service.UserBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus; // Import HttpStatus
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserBookingController {

    private final UserBookingService userBookingService;

    @Autowired
    public UserBookingController(UserBookingService userBookingService) {
        this.userBookingService = userBookingService;
    }

    // ---------------- SIGNUP (IMPROVED) ----------------
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@Valid @RequestBody User user) {
        try {
            userBookingService.signUp(user);
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully.");
        } catch (RuntimeException e) {
            // Maps "User ID already taken." to 409 CONFLICT
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }


    // ---------------- LOGIN ----------------
    // Note: The /login endpoint should ideally be unsecured and handled by a Spring Security filter.
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User user) {
        boolean valid = userBookingService.loginUser(user);
        if (valid)
            return ResponseEntity.ok(Map.of("message", "Login successful."));
        else
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials."));
    }

    // ---------------- FETCH BOOKINGS ----------------
    @GetMapping("/{userId}/bookings")
    public ResponseEntity<?> fetchBookings(@PathVariable String userId) {
        try {
            List<Ticket> tickets = userBookingService.fetchBookings(userId);
            // Use 200 OK even if list is empty, as it's a successful query result
            return ResponseEntity.ok(tickets);
        } catch (RuntimeException e) {
            // Map RuntimeException (e.g., "User not found") to a 404 Not Found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }


    // ---------------- CANCEL BOOKING ----------------
    @DeleteMapping("/{userId}/bookings/{ticketId}")
    public ResponseEntity<?> cancelBooking(@PathVariable String userId, @PathVariable String ticketId) {
        boolean canceled = userBookingService.cancelBooking(userId, ticketId);
        if (canceled)
            return ResponseEntity.ok(Map.of("message", "Ticket canceled successfully."));
        else
            // Changed from badRequest (400) to NOT_FOUND (404) if ticket wasn't found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Ticket not found or cancellation failed."));
    }

    // Inside org.ZETA.controller.UserBookingController

    // ---------------- BOOK TRAIN SEAT (FINAL) ----------------
    @PostMapping("/trains/book-seat")
    public ResponseEntity<?> bookSeat(@Valid @RequestBody BookSeatRequest request) {
        try {
            boolean booked = userBookingService.bookTrainSeat(
                    request.getTrainId(),
                    request.getRow(),
                    request.getSeat(),
                    request.getUserId(),
                    // FINAL FIX: Pass the three new required parameters
                    request.getSource(),
                    request.getDestination(),
                    request.getDateOfTravel()
            );

            if (booked)
                // Success: 201 CREATED
                return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Seat booked successfully."));
            else
                // Failure: Seat already booked (409 CONFLICT)
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Seat already booked."));

        } catch (IllegalArgumentException e) {
            // Catches Invalid coordinates or invalid route (maps to 400 Bad Request)
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            // Catches "User not found" or "Train not found" (maps to 404 Not Found)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}
