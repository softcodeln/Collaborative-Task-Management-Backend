package com.collaborativeapp.task_management_backend.controller;

import com.collaborativeapp.task_management_backend.dto.LoginRequest;
import com.collaborativeapp.task_management_backend.dto.UserRegistrationRequest;
import com.collaborativeapp.task_management_backend.model.User;
import com.collaborativeapp.task_management_backend.security.CustomUserDetails;
import com.collaborativeapp.task_management_backend.security.jwt.JwtUtil;
import com.collaborativeapp.task_management_backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

@RestController // Marks this as a REST Controller
@RequestMapping("/api/auth") // Base path for register endpoints
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    // Inject the AuthService
    @Autowired
    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // Endpoint to register a new user
    // POST http://localhost:8080/api/auth/register
    @PostMapping("/register") //Specific endpoint for user registration
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationRequest request) {
        try {
            // Call the service to register the user
            User registeredUser = authService.registerUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } catch (IllegalArgumentException e) {
            // Handle validation errors (e.g., username or email already exists)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during registration.");
        }
    }

    // --- Endpoint to login a user ---
    // POST http://localhost:8080/api/auth/login
    // Request Body should contain LoginRequest object (usernameOrEmail, password) in JSON
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            // 1. Create an Authentication object with the provided credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(), // Principal (username or email)
                            loginRequest.getPassword()          // Credentials (raw password)
                    )
            );

            // 2. If authentication is successful, generate a JWT
            // Get the UserDetails from the authenticated Authentication object
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String jwt = jwtUtil.generateToken(userDetails);

            // 3. If authentication is successful, set the Authentication object in the SecurityContextHolder
            // This indicates to Spring Security that the current request is authenticated
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 4. Return the JWT in the response body.
            // For simplicity, let's just return the JWT string directly for now
            return ResponseEntity.ok(jwt); // Simple success message for now

        } catch (AuthenticationException e) {
            // If authentication fails (e.g., bad credentials)
            // Return a 401 Unauthorized status
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username/email or password");

        } catch (Exception e) {
            // Catch any other unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during login.");
        }
    }
}
