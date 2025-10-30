package com.example.demo.repository;

import com.example.demo.entity.Movies;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movies,Integer> {



    //    // Method to reset auto-increment after truncation
    @Transactional
    @Modifying
    @Query(value = "ALTER TABLE movies AUTO_INCREMENT = 1", nativeQuery = true)
    void resetAutoIncrement();


}
