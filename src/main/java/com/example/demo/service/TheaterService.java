
package com.example.demo.service;

import com.example.demo.entity.Theaters;
import com.example.demo.repository.TheaterRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    private final TheaterRepository theaterRepository;

    // Constructor to inject the repository
    public TheaterService(TheaterRepository theaterRepository) {
        this.theaterRepository = theaterRepository;
    }


    // EntityManager to execute native queries
    @PersistenceContext
    private EntityManager entityManager;

    // Method to get all theaters
    public List<Theaters> findAll() {
        return theaterRepository.findAll();
    }

    // Method to save a new theater (POST request handler)
    public Theaters createTheater(Theaters theater) {
        return theaterRepository.save(theater); // Save the theater to the database
    }


    @Transactional
    public void deleteTheater(int id) {
        if (theaterRepository.existsById(id)) {  // Check if theater exists
            theaterRepository.deleteById(id);  // Delete theater by ID
            resetAutoIncrement();
        } else {
            throw new RuntimeException("Theater not found with id " + id);
        }
    }


    // Method to reset the AUTO_INCREMENT value after deletion
    private void resetAutoIncrement() {
        String query = "ALTER TABLE theaters AUTO_INCREMENT = 1";
        entityManager.createNativeQuery(query).executeUpdate();
    }
}
