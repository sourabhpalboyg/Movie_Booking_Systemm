package com.example.demo.controller;

import com.example.demo.dto.ShowtimeRequest;
import com.example.demo.entity.Showtimes;
import com.example.demo.service.ShowtimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    @Autowired
    public ShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    // Get all showtimes for a specific movie
    @GetMapping("/{movieId}/showtimes")
    public List<Showtimes> showtimes(@PathVariable("movieId") int movieId) {
        return showtimeService.getShowtimeByMovieId(movieId);
    }

    // Add showtimes for a specific movie
    @PostMapping("/{movieId}/showtimes")
    public List<Showtimes> addShowtimes(@PathVariable("movieId") int movieId, @RequestBody ShowtimeRequest req) {
        return showtimeService.save(movieId, req.getTheaterId(), req);
    }

    // Delete a showtime for a specific movie
    @DeleteMapping("/{movieId}/showtimes/{showtimeId}")
    public void deleteShowtime(@PathVariable("showtimeId") int showtimeId) {
        showtimeService.deleteShowtime(showtimeId);
    }
}


