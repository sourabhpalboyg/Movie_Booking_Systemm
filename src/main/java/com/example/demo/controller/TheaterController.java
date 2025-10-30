package com.example.demo.controller;

import com.example.demo.entity.Theaters;
import com.example.demo.service.TheaterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TheaterController {

    private final TheaterService theaterService;

    // Constructor injection of TheaterService
    public TheaterController(TheaterService theaterService) {
        this.theaterService = theaterService;
    }

    // GET method to retrieve all theaters
    @GetMapping("/theaters")
    public List<Theaters> findAllTheaters() {
        return theaterService.findAll();
    }

    // POST method to add a new theater
    @PostMapping("/theaters")
    public ResponseEntity<Theaters> addTheater(@RequestBody Theaters theater) {
        try {
            // Call the service to save the new theater
            Theaters createdTheater = theaterService.createTheater(theater);
            return new ResponseEntity<>(createdTheater, HttpStatus.CREATED); // 201 Created
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // 500 Internal Server Error
        }
    }

    // DELETE method to delete a theater by ID
    @DeleteMapping("/theaters/{id}")
    public ResponseEntity<String> deleteTheater(@PathVariable int id) {
        try {
            theaterService.deleteTheater(id);  // Call the service to delete the theater by ID
            return new ResponseEntity<>("Theater deleted successfully", HttpStatus.NO_CONTENT); // 204 No Content
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND); // 404 Not Found if theater doesn't exist
        }
    }
}




