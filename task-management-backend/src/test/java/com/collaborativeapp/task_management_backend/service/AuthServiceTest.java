package com.collaborativeapp.task_management_backend.service; // Adjust package if needed

import com.collaborativeapp.task_management_backend.dto.UserRegistrationRequest; // Import DTO
import com.collaborativeapp.task_management_backend.model.User; // Import User entity
import com.collaborativeapp.task_management_backend.repository.UserRepository; // Import UserRepository
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any; // Import any() matcher

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        // No specific setup needed for these simple mocks in this example.
    }

    @Test
    void testRegisterUser_Successful() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("rawpassword");

        // Mock the userRepository to return an empty Optional (user not found) for findByUsername/Email
        Mockito.when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.empty());
        Mockito.when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        // Mock the passwordEncoder to return a hashed password
        Mockito.when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedpassword");

        // Mock the userRepository to return the saved user when save() is called
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername(request.getUsername());
        savedUser.setEmail(request.getEmail());
        savedUser.setPassword("hashedpassword");
        savedUser.setRole("ROLE_USER"); // Default role
        Mockito.when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User registeredUser = authService.registerUser(request);

        // Assert
        assertNotNull(registeredUser);
        assertEquals(request.getUsername(), registeredUser.getUsername());
        assertEquals(request.getEmail(), registeredUser.getEmail());
        assertEquals("hashedpassword", registeredUser.getPassword());
        assertEquals("ROLE_USER", registeredUser.getRole());

        // Verify that the userRepository methods were called
        Mockito.verify(userRepository).findByUsername(request.getUsername());
        Mockito.verify(userRepository).findByEmail(request.getEmail());
        Mockito.verify(passwordEncoder).encode(request.getPassword());
        Mockito.verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_UsernameAlreadyExists() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("existinguser");
        request.setEmail("new@example.com");
        request.setPassword("rawpassword");

        // Mock the userRepository to return an existing user when findByUsername is called
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername(request.getUsername());
        Mockito.when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.of(existingUser));

        // Act and Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.registerUser(request);
        });
        assertEquals("Username already exists", exception.getMessage());

        // Verify that findByUsername was called
        Mockito.verify(userRepository).findByUsername(request.getUsername());
        // Verify that findByEmail and save were NOT called
        Mockito.verify(userRepository, Mockito.never()).findByEmail(any());
        Mockito.verify(userRepository, Mockito.never()).save(any());
        Mockito.verify(passwordEncoder, Mockito.never()).encode(any());
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("newuser");
        request.setEmail("existing@example.com");
        request.setPassword("rawpassword");

        // Mock the userRepository to return an empty Optional for username, but an existing user for email
        Mockito.when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.empty());
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setEmail(request.getEmail());
        Mockito.when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingUser));

        // Act and Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.registerUser(request);
        });
        assertEquals("Email already exists", exception.getMessage());

        // Verify that findByUsername and findByEmail were called
        Mockito.verify(userRepository).findByUsername(request.getUsername());
        Mockito.verify(userRepository).findByEmail(request.getEmail());
        // Verify that save and encode were NOT called
        Mockito.verify(userRepository, Mockito.never()).save(any());
        Mockito.verify(passwordEncoder, Mockito.never()).encode(any());
    }

    // TODO: You could add tests for edge cases or validation scenarios if your AuthService has more complex logic.
}