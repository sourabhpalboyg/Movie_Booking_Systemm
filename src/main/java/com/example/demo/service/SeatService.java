package com.example.demo.service;

import com.example.demo.entity.Seats;
import com.example.demo.entity.Theaters;
import com.example.demo.repository.SeatRepository;
import com.example.demo.repository.TheaterRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final TheaterRepository theaterRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public SeatService(SeatRepository seatRepository, TheaterRepository theaterRepository) {
        this.seatRepository = seatRepository;
        this.theaterRepository = theaterRepository;
    }

    // Get all seats
    public List<Seats> findAll() {
        return seatRepository.findAll();
    }

    // Get seats by theaterId
    public List<Seats> getSeatsbyTheaterId(int theaterId) {
        Optional<Theaters> result = theaterRepository.findById(theaterId);

        if (result.isPresent()) {
            return seatRepository.findByTheaterId(result.get());
        } else {
            throw new RuntimeException("Theater not found with id: " + theaterId);
        }
    }

    // Create or update a seat
    public Seats saveSeat(Seats seat) {
        return seatRepository.save(seat);  // Will either create or update the seat based on the ID
    }

    // Update a seat by ID
    public Seats updateSeat(int seatId, Seats updatedSeat) {
        Optional<Seats> existingSeat = seatRepository.findById(seatId);
        if (existingSeat.isPresent()) {
            Seats seat = existingSeat.get();
            seat.setSeatNumber(updatedSeat.getSeatNumber());
            seat.setBooked(updatedSeat.isBooked());
            seat.setTheaterId(updatedSeat.getTheaterId());
            return seatRepository.save(seat);
        }
        return null;  // Return null if seat not found, you can also throw an exception here
    }

    // Method to book a seat
    @Transactional
    public Seats bookSeat(int seatId) {
        Optional<Seats> seatOpt = seatRepository.findById(seatId);

        if (seatOpt.isPresent()) {
            Seats seat = seatOpt.get();

            // If the seat is already booked, we can either throw an exception or return a message
            if (seat.isBooked()) {
                throw new RuntimeException("Seat is already booked.");
            }

            // Mark the seat as booked
            seat.setBooked(true);  // Set the `booked` field to true (true means booked)

            // Save the updated seat
            seatRepository.save(seat);

            // Return the booked seat
            return seat;
        } else {
            throw new RuntimeException("Seat not found with id: " + seatId);
        }
    }

    // Delete a seat by ID
    @Transactional
    public void deleteSeat(int seatId) {
        Optional<Seats> seat = seatRepository.findById(seatId);
        if (seat.isPresent()) {
            seatRepository.deleteById(seatId);
            resetAutoIncrement();  // Reset AUTO_INCREMENT after deletion
        } else {
            throw new RuntimeException("Seat not found with id: " + seatId);
        }
    }

    @Transactional
    private void resetAutoIncrement() {
        // SQL query to get the highest seat ID
        String query = "SELECT MAX(seat_id) FROM seats";
        Integer maxSeatId = (Integer) entityManager.createNativeQuery(query).getSingleResult();

        // If there's no seat, reset to 1, otherwise reset to the next ID
        if (maxSeatId == null) {
            entityManager.createNativeQuery("ALTER TABLE seats AUTO_INCREMENT = 1").executeUpdate();
        } else {
            entityManager.createNativeQuery("ALTER TABLE seats AUTO_INCREMENT = " + (maxSeatId + 1)).executeUpdate();
        }
    }
}



