package com.collaborativeapp.task_management_backend.service;

import com.collaborativeapp.task_management_backend.model.User;
import com.collaborativeapp.task_management_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service; // Import Service

import java.util.List;
import java.util.Optional;

@Service // Marks this class as a Spring Service component
public class UserService {

    private final UserRepository userRepository;

    // Inject the UserRepository
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Method to create a new user
    public User createUser(User user) {
        // TODO: Add validation (e.g., check if username/email already exists)
        // TODO: Hash the password before saving! (Crucial security step)
        // Example: user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // Method to get a user by ID
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // Method to get a user by username (using the custom repository method)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Method to get a user by email (using the custom repository method)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }


    // Method to get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Method to update an existing user (basic version)
    public User updateUser(Long id, User updatedUserDetails) {
        Optional<User> existingUserOptional = userRepository.findById(id);

        if (existingUserOptional.isPresent()) {
            User existingUser = existingUserOptional.get();

            // Update fields (consider which fields should be updatable)
            existingUser.setUsername(updatedUserDetails.getUsername());
            // TODO: Handle password updates carefully (requires re-hashing)
            // existingUser.setPassword(updatedUserDetails.getPassword());
            existingUser.setEmail(updatedUserDetails.getEmail());
            // Update other fields as you add them

            return userRepository.save(existingUser);
        } else {
            throw new RuntimeException("User with ID " + id + " not found");
        }
    }

    // Method to delete a user
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // Add more complex user-related business logic methods here
}