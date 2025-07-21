package com.collaborativeapp.task_management_backend.service; // Adjust package if needed

import com.collaborativeapp.task_management_backend.model.User; // Import User entity
import com.collaborativeapp.task_management_backend.repository.UserRepository; // Import UserRepository
import org.junit.jupiter.api.BeforeEach; // Import BeforeEach for JUnit 5
import org.junit.jupiter.api.Test; // Import Test for JUnit 5
import org.junit.jupiter.api.extension.ExtendWith; // Import ExtendWith for JUnit 5
import org.mockito.InjectMocks; // Import InjectMocks from Mockito
import org.mockito.Mock; // Import Mock from Mockito
import org.mockito.Mockito; // Import Mockito class for static methods
import org.mockito.junit.jupiter.MockitoExtension; // Import MockitoExtension for JUnit 5
import org.mockito.stubbing.OngoingStubbing;

import javax.swing.text.html.Option;
import java.util.Arrays; // Import Arrays
import java.util.List; // Import List
import java.util.Optional; // Import Optional

import static org.junit.jupiter.api.Assertions.*; // Import JUnit 5 static assertion methods


// Use MockitoExtension for JUnit 5 to enable Mockito annotations
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    // InjectMocks: Creates an instance of UserService and injects the mocked UserRepository into it
    @InjectMocks
    private UserService userService;

    // Mock: Creates a mock instance of UserRepository
    @Mock
    private UserRepository userRepository;

    // @BeforeEach method runs before each test method
    @BeforeEach
    void setUp() {
//        System.out.println("UserServiceTest started : ");
    }

    // --- Test Methods ---

    @Test // Marks this as a test method
    void testGetUserById_Found() {
        // Arrange (Set up test data and mock behavior)
        Long userId = 1L;
        User testUser = new User();
        testUser.setId(userId);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedpassword"); // Password doesn't matter for this test
        testUser.setRole("ROLE_USER");

        // Tell Mockito what to do when userRepository.findById(userId) is called
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act (Call the method being tested)a
        Optional<User> result = userService.getUserById(userId);

        // Assert (Check the outcome)
        assertTrue(result.isPresent(), "User should be found"); // Assert user is present
        assertEquals(testUser.getUsername(), result.get().getUsername(), "Returned user username should match"); // Assert username matches

        // Optional: Verify that userRepository.findById was called exactly once with the correct ID
        Mockito.verify(userRepository).findById(userId);
    }

    @Test
    void testGetUserById_NotFound() {
        // Arrange
        Long userId = 2L;

        // Tell Mockito to return empty when userRepository.findById(userId) is called
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertFalse(result.isPresent(), "User should not be found"); // Assert user is not present

        // Optional: Verify that userRepository.findById was called exactly once with the correct ID
        Mockito.verify(userRepository).findById(userId);
    }

    @Test
    void testGetAllUsers() {
        // Arrange
        User user1 = new User(); user1.setId(1L); user1.setUsername("user1");
        User user2 = new User(); user2.setId(2L); user2.setUsername("user2");
        List<User> allUsers = Arrays.asList(user1, user2);

        // Tell Mockito to return the list of users when userRepository.findAll() is called
        Mockito.when(userRepository.findAll()).thenReturn(allUsers);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertNotNull(result, "Result list should not be null");
        assertEquals(2, result.size(), "Should return 2 users");
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());

        // Verify
        Mockito.verify(userRepository).findAll();
    }

    @Test
    void testCreateUser(){
        // Arrange
        User user = new User();
        user.setId(1L); // Set ID to 1 for the sake of the test
        user.setUsername("newUser");
        user.setEmail("testUser@gmail.com");
        user.setPassword("password123");

        // Tell Mockito what to do when user will be saved in the repository.
        Mockito.when(userRepository.save(user)).thenReturn(user);

        User user1 = userService.createUser(user);

        //Assert
        assertEquals("newUser", user1.getUsername());
        assertEquals("testUser@gmail.com", user1.getEmail());
        assertEquals("password123", user1.getPassword());

        // Verify
        Mockito.verify(userRepository).save(user);
    }

    @Test
    void testUpdateUser() {
        // Arrange
        Long userId = 1L;
        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setUsername("oldUsername");
        existingUser.setEmail("oldUser@gmal.com");
        existingUser.setPassword("oldPassword");

        User updatedUser = new User();
        updatedUser.setId(userId);
        updatedUser.setUsername("newUsername");
        updatedUser.setEmail("newUser@gmail.com");
        updatedUser.setPassword("newPassword");

        // Tell Mockito what to Mock when user will be saved in the repository.
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        Mockito.when(userRepository.save(existingUser)).thenReturn(updatedUser);

        User user1 = userService.updateUser(userId, updatedUser);

        // Assert
        assertEquals(userId, user1.getId());
        assertEquals("newUsername", user1.getUsername());
        assertEquals("newUser@gmail.com", user1.getEmail());
        assertEquals("newPassword", user1.getPassword());

        // Verify
        Mockito.verify(userRepository).findById(userId);
        Mockito.verify(userRepository).save(existingUser);
    }

    @Test
    void testFindByUsername() {
        // Arrange
        String username = "testuser";
        User testUser = new User();
        testUser.setId(1L);
        testUser.setUsername(username);
        testUser.setEmail("testUser@gmail.com");
        testUser.setPassword("hashedpassword");

        // Tell Mockito what to do when userRepository.findByUsername(username) is called
        Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

        // Act
        Optional<User> user1 = userService.getUserByUsername(username);

        // Assert
        assertTrue(user1.isPresent(), "User should be found");
        assertEquals(testUser.getUsername(), user1.get().getUsername(), "Returned user username should match");

        //Verify
        Mockito.verify(userRepository).findByUsername(username);
    }

    @Test
    void testFindByEmail(){
        String email = "testmail@gmail.com";
        User testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail(email);
        testUser.setPassword("hashedpassword");

        // Tell Mockito what to do when userRepository.findByEmail(email) is called
        Mockito.when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        Optional<User> user1 = userService.getUserByEmail(email);

        // Assert
        assertTrue(user1.isPresent(), "User should be found");
        assertEquals(testUser.getEmail(), user1.get().getEmail(), "Returned user email should match");
    }

    @Test
    void testDeleteUser() {
        // Arrange
        Long userId = 1L;

        // Act
        userService.deleteUser(userId);

        // Assert
        Mockito.verify(userRepository).deleteById(userId);
    }

}