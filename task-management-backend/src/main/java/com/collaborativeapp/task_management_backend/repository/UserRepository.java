package com.collaborativeapp.task_management_backend.repository;

import com.collaborativeapp.task_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository; // Optional but good practice

import java.util.Optional; // Import Optional

@Repository // Optional annotation
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA automatically provides standard CRUD methods.

    // --- Custom Query Methods ---
    // You'll often need to find a user by their username.
    // Spring Data JPA can generate the query for you based on the method name.
    Optional<User> findByUsername(String username);

    // You might also need to find a user by email
    Optional<User> findByEmail(String email);

    // You can add other query methods here as needed
}