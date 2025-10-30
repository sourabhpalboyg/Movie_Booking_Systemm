package com.example.demo.repository;

import com.example.demo.entity.Movies;
import com.example.demo.entity.Showtimes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtimes, Integer> {

    List<Showtimes> findByMovieId(Movies movie);


}