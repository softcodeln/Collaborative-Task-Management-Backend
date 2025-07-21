package com.collaborativeapp.task_management_backend.service; // Adjust package if needed

import com.collaborativeapp.task_management_backend.model.User; // Import your User entity
import com.collaborativeapp.task_management_backend.repository.UserRepository; // Import UserRepository
import com.collaborativeapp.task_management_backend.security.CustomUserDetails; // Import CustomUserDetails
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails; // Import UserDetails
import org.springframework.security.core.userdetails.UserDetailsService; // Import UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Import UsernameNotFoundException
import org.springframework.stereotype.Service; // Import Service

import java.util.Optional; // Import Optional

@Service // Marks this as a Spring Service component
// Important: Implement Spring Security's UserDetailsService interface
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // This method is called by Spring Security during authentication
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // Find the user by username or email using your repository
        Optional<User> userOptional = userRepository.findByUsername(usernameOrEmail);

        // If not found by username, try finding by email (matching the LoginRequest DTO flexibility)
        if (!userOptional.isPresent()) {
            userOptional = userRepository.findByEmail(usernameOrEmail);
        }

        // If the user is still not found, throw UsernameNotFoundException
        if (!userOptional.isPresent()) {
            throw new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail);
        }

        // If user is found, create and return your CustomUserDetails object
        User user = userOptional.get();
        return new CustomUserDetails(user); // Wrap your User entity in CustomUserDetails
    }

    // You could add other methods here if needed, but loadUserByUsername is the core requirement for Spring Security
}