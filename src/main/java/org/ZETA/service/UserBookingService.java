package org.ZETA.service;

import org.ZETA.DTO.TrainSummary;
import org.ZETA.entities.Ticket;
import org.ZETA.entities.Train;
import org.ZETA.entities.User;
import org.ZETA.repository.TicketRepository;
import org.ZETA.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserBookingService {

    private final UserRepository userRepository;
    private final TrainService trainService;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserBookingService(UserRepository userRepository,
                              TrainService trainService,
                              TicketRepository ticketRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.trainService = trainService;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------- SIGNUP ----------------
    public User signUp(User user) {
        if (userRepository.findByUserId(user.getUserId()).isPresent()) {
            System.out.println("⚠️ User already exists with ID: " + user.getUserId());
            throw new RuntimeException("User ID already taken.");
        }

        String hashed = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashed);

        // FIX: Assign return value to remove "never used" warning
        User savedUser = userRepository.save(user);
        System.out.println("✅ User registered successfully: " + user.getUserId());
        return savedUser;
    }

    // ---------------- LOGIN ----------------
    public Boolean loginUser(User user) {
        Optional<User> foundUserOptional = userRepository.findByUserId(user.getUserId());

        if (foundUserOptional.isEmpty()) {
            System.out.println("❌ User not found: " + user.getUserId());
            return false;
        }

        User existingUser = foundUserOptional.get();
        boolean valid = passwordEncoder.matches(user.getPassword(), existingUser.getPassword());

        if (!valid) {
            System.out.println("❌ Invalid password for user: " + user.getUserId());
            return false;
        }

        System.out.println("✅ Login successful for user: " + user.getUserId());
        return true;
    }

    // ---------------- FETCH BOOKINGS ----------------
    public List<Ticket> fetchBookings(String userId) {
        // FIX: Use orElseThrow for clean error handling
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        List<Ticket> tickets = user.getTicketsBooked();

        if (tickets == null || tickets.isEmpty()) {
            System.out.println("ℹ️ No bookings found for user: " + userId);
            return Collections.emptyList();
        }
        return tickets;
    }

    // Inside org.ZETA.service.UserBookingService

    @Transactional
    public Boolean cancelBooking(String userId, String ticketId) {
        // ... (User and Ticket lookup logic remains unchanged) ...
        Optional<User> userOptional = userRepository.findByUserId(userId);
        if (userOptional.isEmpty()) return false;
        User user = userOptional.get();

        List<Ticket> tickets = user.getTicketsBooked();
        Ticket ticketToRemove = tickets.stream()
                .filter(t -> t.getTicketId().equals(ticketId))
                .findFirst()
                .orElse(null);

        if (ticketToRemove == null) { /* ... */ return false; }

        // 1. Remove ticket from user's list and save user
        tickets.remove(ticketToRemove);
        user.setTicketsBooked(tickets);
        userRepository.save(user);

        // 2. Delete from the dedicated Ticket collection
        ticketRepository.deleteByTicketId(ticketId);

        // 3. Update Train seats (revert seat status)
        try {
            String trainId = ticketToRemove.getTrain().getTrainId();
            int row = ticketToRemove.getRow();
            int seat = ticketToRemove.getSeat();

            // 🛠️ FIX: Call a dedicated method in the TrainService to handle the update
            trainService.revertSeatAvailability(trainId, row, seat);

            System.out.println("✅ Seat availability reverted for Train ID: " + trainId);

        } catch (RuntimeException e) {
            System.err.println("⚠️ Could not update seat status for canceled ticket: " + e.getMessage());
        }

        System.out.println("✅ Ticket canceled successfully: " + ticketId);
        return true;
    }
    // In TrainService.java

// Assuming you have a TrainRepository injected here:
// @Autowired
// private TrainRepository trainRepository;

    // Inside org.ZETA.service.UserBookingService
// Inside org.ZETA.service.UserBookingService

// Note: Ensure the class is annotated with @Service

    // Inside org.ZETA.service.UserBookingService
// ---------------- BOOK TRAIN SEAT (FINAL) ----------------
    @Transactional
    public Boolean bookTrainSeat(String trainId, int row, int seat, String userId,
                                 String source, String destination, String dateOfTravel) {

        // Initial null check is primarily handled by @NotBlank on DTO
        if (trainId == null || userId == null) {
            throw new IllegalArgumentException("Invalid trainId or userId provided.");
        }

        // 1. Fetch train (FIX: Call through injected trainService)
        Train train = trainService.getTrainById(trainId);

        // 2. VALIDATE ROUTE EXISTENCE AND ORDER (NEW LOGIC)
        List<String> stations = train.getStations();
        int sourceIndex = stations.indexOf(source);
        int destIndex = stations.indexOf(destination);

        // Check 2a: Stations exist on the route
        if (sourceIndex == -1 || destIndex == -1) {
            throw new IllegalArgumentException("Invalid route: Source or destination station not found on this train's route.");
        }

        // Check 2b: Destination comes after source
        if (sourceIndex >= destIndex) {
            throw new IllegalArgumentException("Invalid route: Destination must be after the source station.");
        }

        // 3. VALIDATE SEAT AVAILABILITY AND BOUNDS
        List<List<Integer>> seats = train.getSeats();

        if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size()) {
            throw new IllegalArgumentException("Invalid seat position. Coordinates are out of bounds.");
        }

        if (seats.get(row).get(seat) == 1) {
            System.out.println("⚠️ Seat already booked for Train ID: " + trainId);
            return false; // Returns false for 409 Conflict
        }

        // 4. FETCH USER
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // --- EXECUTE TRANSACTION ---

        // 5. Mark seat as booked on the Train record
        seats.get(row).set(seat, 1);
        train.setSeats(seats);
        trainService.updateTrain(train.getTrainId(), train);
        System.out.println("✅ Seat marked on Train ID: " + trainId);

        // 6. Create and save new Ticket
        Ticket ticket = new Ticket();
        ticket.setTicketId(UUID.randomUUID().toString());
        ticket.setUser(userId);

        // Set new route details
        ticket.setSource(source);
        ticket.setDestination(destination);
        ticket.setDateOfTravel(dateOfTravel);

        ticket.setTrain(new TrainSummary(train.getTrainId(), train.getTrainNo()));
        ticket.setRow(row);
        ticket.setSeat(seat);

        ticketRepository.save(ticket);

        // 7. Add ticket to user's bookings list
        List<Ticket> userTickets = user.getTicketsBooked();
        if (userTickets == null) userTickets = new ArrayList<>();
        userTickets.add(ticket);
        user.setTicketsBooked(userTickets);
        userRepository.save(user);

        return true;
    }
}