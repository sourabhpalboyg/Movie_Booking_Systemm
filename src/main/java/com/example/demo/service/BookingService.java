package com.example.demo.service;

import com.example.demo.entity.Bookings;
import com.example.demo.entity.Seats;
import com.example.demo.entity.Showtimes;
import com.example.demo.entity.Users;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.SeatRepository;
import com.example.demo.repository.ShowtimeRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct; // Correct annotation for Spring Boot 3.x
import jakarta.persistence.EntityManager;  // Changed to jakarta.persistence
import jakarta.persistence.PersistenceContext;  // Changed to jakarta.persistence
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final ShowtimeRepository showtimeRepository;

    @PersistenceContext
    private EntityManager entityManager;  // Correct EntityManager injection with jakarta.persistence

    @Autowired
    public BookingService(BookingRepository bookingRepository, SeatRepository seatRepository, UserRepository userRepository, ShowtimeRepository showtimeRepository) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
        this.showtimeRepository = showtimeRepository;
    }

    // Debugging EntityManager injection (Optional)
    @PostConstruct
    public void checkEntityManager() {
        if (entityManager == null) {
            throw new IllegalStateException("EntityManager is not injected properly!"); // Custom exception for debugging
        }
    }

    public List<Bookings> findAll() {
        return bookingRepository.findAll();
    }

    public Bookings findBookingById(int id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking id not found: " + id));
    }

    // Method to book tickets
    public void bookTicket(int userId, int showtimeId, int noOfSeats, String selectedSeatsIds) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Showtimes showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Showtime not found: " + showtimeId));

        Bookings booking = new Bookings();
        booking.setUserId(user);
        booking.setShowtimeId(showtime);
        booking.setBookingDate(LocalDateTime.now());
        booking.setNumTickets(noOfSeats);

        Bookings savedBooking = bookingRepository.save(booking);

        String[] seatIds = selectedSeatsIds.split(",");
        List<Seats> selectedSeats = new ArrayList<>();

        for (String seatId : seatIds) {
            Seats seat = seatRepository.findById(Integer.parseInt(seatId))
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));
            selectedSeats.add(seat);

            seat.setBooked(true);
            seatRepository.save(seat);
        }

        savedBooking.setSeats(selectedSeats);
        bookingRepository.save(savedBooking);
    }

    // Method to delete booking
    @Transactional
    public boolean deleteBooking(int id) {
        Bookings booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));

        List<Seats> seats = booking.getSeats();
        for (Seats seat : seats) {
            seat.setBooked(false);
            seatRepository.save(seat);
        }

        bookingRepository.delete(booking);

        // Reset the auto-increment value of the booking table (for MySQL)
        resetBookingIdSequence();

        return true;
    }

    // Reset the auto-increment value for MySQL
    @Transactional
    public void resetBookingIdSequence() {
        String query = "ALTER TABLE bookings AUTO_INCREMENT = 1";  // Reset to 1 or the last max value
        entityManager.createNativeQuery(query).executeUpdate();
    }
}