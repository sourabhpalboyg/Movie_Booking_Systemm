package com.example.demo.service;

import com.example.demo.dto.ShowtimeRequest;
import com.example.demo.dto.ShowtimeRequest.ShowtimeDetails;
import com.example.demo.entity.Movies;
import com.example.demo.entity.Showtimes;
import com.example.demo.entity.Theaters;
import com.example.demo.repository.ShowtimeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public ShowtimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    public List<Showtimes> findAllShowtimes() {
        return showtimeRepository.findAll();
    }

    public Optional<Showtimes> findShowtimeById(int id) {
        return showtimeRepository.findById(id);
    }

    public void createShowtime(Showtimes showtime) {
        showtimeRepository.save(showtime);
    }

    public void updateShowtime(Showtimes showtime) {
        showtimeRepository.save(showtime);
    }

    public void deleteShowtime(int id) {
        showtimeRepository.deleteById(id);
    }

    // Get all showtimes for a specific movie
    public List<Showtimes> getShowtimeByMovieId(int movieId) {
        Movies movie = new Movies();
        movie.setMovie_id(movieId);
        return showtimeRepository.findByMovieId(movie);
    }

    // Save multiple showtimes for a movie and theater using ShowtimeRequest data
    public List<Showtimes> save(int movieId, int theaterId, ShowtimeRequest req) {
        Movies movie = new Movies();
        movie.setMovie_id(movieId);

        Theaters theater = new Theaters();
        theater.setTheaterId(theaterId);

        List<Showtimes> savedShowtimes = new ArrayList<>();

        for (ShowtimeDetails details : req.getShowtimes()) {
            Showtimes showtime = new Showtimes();
            showtime.setMovieId(movie);
            showtime.setTheaterId(theater);
            showtime.setShowDate(details.getShowDate());
            showtime.setShowTime(details.getShowTime());

            showtimeRepository.save(showtime);
            savedShowtimes.add(showtime);
        }

        return savedShowtimes;
    }

    // New method: Truncate showtimes table safely (disable FK checks)
    @Transactional
    public void truncateShowtimesTable() {
        // Disable foreign key checks
        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();

        // Truncate table (deletes all rows + resets AUTO_INCREMENT)
        entityManager.createNativeQuery("TRUNCATE TABLE showtimes").executeUpdate();

        // Enable foreign key checks back
        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
    }
}
