package com.collaborativeapp.task_management_backend.controller;

import com.collaborativeapp.task_management_backend.model.User;
import com.collaborativeapp.task_management_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController // Marks this as a REST Controller
@RequestMapping("/api/users") // Base path for user endpoints
public class UserController {

    private final UserService userService;

    // Inject the UserService
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Endpoint to get all users
    // GET http://localhost:8080/api/users
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Endpoint to get a user by ID
    // GET http://localhost:8080/api/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok) // If user is present, return 200 OK
                .orElseGet(() -> ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    // Endpoint to create a new user
    // POST http://localhost:8080/api/users
    // Request Body should contain User object (username, password, email) in JSON
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Return 201 Created
    public User createUser(@RequestBody User user) {
        // The service handles validation and password hashing (TODO)
        return userService.createUser(user);
    }

    // TODO: Add PUT and DELETE endpoints for users later, considering
    // who should be authorized to perform these actions.

    // You can add more specific user-related endpoints here, e.g.,
    // @GetMapping("/by-username/{username}")
    // public ResponseEntity<User> getUserByUsername(@PathVariable String username) { ... }
}