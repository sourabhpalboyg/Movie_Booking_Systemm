package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST method to create a new user
    @PostMapping
    public ResponseEntity<Users> createUser(@RequestBody Users user) {
        try {
            Users createdUser = userService.createUser(user);
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED); // 201 Created
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // 500 Internal Server Error
        }
    }

    // GET method to retrieve all users
    @GetMapping
    //@PreAuthorize("hasRole('ADMIN')")
    public List<Users> getAllUsers() {
        return userService.findAllUsers(); // Retrieve all users from the database
    }

    // GET method to retrieve a user by ID
    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable int id) {
        Optional<Users> user = userService.findUserById(id);
        return user.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND)); // 404 Not Found if user doesn't exist
    }

    // PUT method to update a user
    @PutMapping("/{id}")
    public ResponseEntity<Users> updateUser(@PathVariable int id, @RequestBody Users user) {
        user.setUserId(id); // Set the user ID from the URL
        Users updatedUser = userService.updateUser(user); // Update the user
        return new ResponseEntity<>(updatedUser, HttpStatus.OK); // 200 OK
    }

    // DELETE method to delete a user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        userService.deleteUser(id); // Delete the user by ID
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
    }
}



//package com.example.demo.controller;
//
//import com.example.demo.dto.AuthRequest;
//import com.example.demo.entity.Users;
//import com.example.demo.service.UserService;
//import com.example.demo.repository.UserRepository;
//import com.example.demo.config.JwtUtil;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.*;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Optional;
//
//@RestController
//public class UserController {
//
//    private final UserService userService;
//
//    @Autowired
//    private UserRepository usersRepo;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private AuthenticationManager authManager;
//
//    @Autowired
//    private PasswordEncoder encoder;
//
//    @Autowired
//    public UserController(UserService userService) {
//        this.userService = userService;
//    }
//
//    // Auth endpoints
//
//    @PostMapping("/auth/register")
//    public ResponseEntity<String> register(@RequestBody Users user) {
//        user.setPass(encoder.encode(user.getPass()));
//        if (user.getRole() == null || user.getRole().isEmpty()) {
//            user.setRole("ROLE_USER");
//        }
//        usersRepo.save(user);
//        return ResponseEntity.ok("User registered successfully!");
//    }
//
//    @PostMapping("/auth/login")
//    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
//        try {
//            authManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(request.getUserName(), request.getPass()));
//        } catch (BadCredentialsException ex) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
//        }
//        String token = jwtUtil.generateToken(request.getUserName());
//        return ResponseEntity.ok(token);
//    }
//
//    // Existing user CRUD endpoints
//
//    @GetMapping("/api/users")
//    public List<Users> getAllUsers() {
//        return userService.findAllUsers();
//    }
//
//    @GetMapping("/api/users/{id}")
//    public ResponseEntity<Users> getUserById(@PathVariable int id) {
//        Optional<Users> user = userService.findUserById(id);
//        return user.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
//                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    @PostMapping("/api/users")
//    public ResponseEntity<Users> createUser(@RequestBody Users user) {
//        try {
//            Users createdUser = userService.createUser(user);
//            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
//        } catch (Exception e) {
//            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//
//    @PutMapping("/api/users/{id}")
//    public ResponseEntity<Users> updateUser(@PathVariable int id, @RequestBody Users user) {
//        user.setUserId(id);
//        Users updatedUser = userService.updateUser(user);
//        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
//    }
//
//    @DeleteMapping("/api/users/{id}")
//    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
//        userService.deleteUser(id);
//        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//    }
//}
