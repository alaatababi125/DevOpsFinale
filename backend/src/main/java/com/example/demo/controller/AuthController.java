package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        // 1. Check if user already exists
        if (userRepository.findByUsername(user.getUsername()) != null) {
            return ResponseEntity.badRequest().body("Username is already taken!");
        }
        
        // 2. STOPS NULL NUMBERS: Enforce that phone number is mandatory during signup
        if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("A valid phone number is required to register an account!");
        }

        user.setRole("ROLE_CLIENT"); // Default role
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername());
        
        // Simple password check (Note: In a real app, use BCrypt)
        if (user != null && user.getPassword().equals(loginRequest.getPassword())) {
            // This returns the complete user row from MySQL (id, username, password, role, phoneNumber)
            return ResponseEntity.ok(user); 
        }
        
        return ResponseEntity.status(401).body("Invalid username or password");
    }
}