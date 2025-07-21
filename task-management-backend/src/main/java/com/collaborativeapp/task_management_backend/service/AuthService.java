package com.collaborativeapp.task_management_backend.service;

import com.collaborativeapp.task_management_backend.model.User; // Import User entity
import com.collaborativeapp.task_management_backend.repository.UserRepository; // Import UserRepository
import com.collaborativeapp.task_management_backend.dto.UserRegistrationRequest; // Import the DTO
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Import PasswordEncoder
import org.springframework.stereotype.Service; // Import Service

@Service // Marks this class as a Spring Service component
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Inject UserRepository and PasswordEncoder
    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder; // Initialize PasswordEncoder
    }

    // Method to register a new user
    public User registerUser(UserRegistrationRequest request) {
        // 1. Basic Validation (check if username or email already exists)
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        // TODO: Add more validation (e.g., password complexity, email format)

        // 2. Create a new User entity
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        // 3. Hash the password before saving! CRUCIAL SECURITY STEP
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Hash the raw password

        // 4. Save the User entity using the repository
        return userRepository.save(user);
    }

    // TODO: Add login logic here later
    // TODO: Add methods for password reset, email verification, etc. here

}