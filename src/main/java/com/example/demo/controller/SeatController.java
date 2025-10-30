package com.example.demo.controller;

import com.example.demo.entity.Seats;
import com.example.demo.entity.Theaters;
import com.example.demo.service.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theaters")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    // Get all seats for a specific theater
    @GetMapping("/{theaterId}/seats")
    public List<Seats> getAllSeats(@PathVariable int theaterId) {
        return seatService.getSeatsbyTheaterId(theaterId);
    }

    // Create or update a seat
    @PostMapping("/{theaterId}/seats")
    public ResponseEntity<Seats> createSeat(@PathVariable int theaterId, @RequestBody Seats seat) {
        // Set the theaterId for the seat (theaterId should be set as a Theaters object)
        Theaters theater = new Theaters();
        theater.setTheaterId(theaterId);
        seat.setTheaterId(theater);


        // Save the seat and return the response
        Seats createdSeat = seatService.saveSeat(seat);
        return new ResponseEntity<>(createdSeat, HttpStatus.CREATED);
    }

    // Update seat details by seatId
    @PutMapping("/seats/{seatId}")
    public ResponseEntity<Seats> updateSeat(@PathVariable int seatId, @RequestBody Seats updatedSeat) {
        Seats updated = seatService.updateSeat(seatId, updatedSeat);
        if (updated != null) {
            return new ResponseEntity<>(updated, HttpStatus.OK); // 200 OK if updated
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND); // 404 if seat not found
        }
    }

    // Delete a seat by seatId
    @DeleteMapping("/seats/{seatId}")
    public ResponseEntity<Void> deleteSeat(@PathVariable int seatId) {
        seatService.deleteSeat(seatId); // Delete the seat
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
    }
}




