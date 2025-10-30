package com.example.demo.service;

import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create a new user
    public Users createUser(Users user) {
        // Encode password before saving
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        return userRepository.save(user);
    }

    // Get all users
    public List<Users> findAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    public Optional<Users> findUserById(int userId) {
        return userRepository.findById(userId);
    }

    // Update a user
    public Users updateUser(Users user) {
        return userRepository.save(user);
    }

    // Delete a user and reset AUTO_INCREMENT
    @Transactional
    public void deleteUser(int userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
            resetAutoIncrement();
        } else {
            throw new RuntimeException("User not found with id " + userId);
        }
    }

    // Reset AUTO_INCREMENT
    private void resetAutoIncrement() {
        String query = "ALTER TABLE users AUTO_INCREMENT = 1";
        entityManager.createNativeQuery(query).executeUpdate();
    }
}
