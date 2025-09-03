package com.group1.capstone.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.group1.capstone.model.entity.User;

import jakarta.transaction.Transactional;

@SpringBootTest
public class UserRepositoryTest {
    
    @Autowired
    UserRepository userRepo;

    private List<User> expectedUsers;

    @BeforeEach
    void setup() {
        expectedUsers = new ArrayList<User>();
        
        // Create test users with unique data to avoid conflicts
        User user1 = new User();
        user1.setFirstName("John");
        user1.setLastName("Doe");
        user1.setUsername("johndoe_test");
        user1.setEmail("john.doe.test@example.com");
        user1.setRole("USER");
        user1.setPassword("password123");
        user1.setContactNumber("1234567890");
        
        User user2 = new User();
        user2.setFirstName("Jane");
        user2.setLastName("Smith");
        user2.setUsername("janesmith_test");
        user2.setEmail("jane.smith.test@example.com");
        user2.setRole("ADMIN");
        user2.setPassword("password456");
        user2.setContactNumber("0987654321");
        
        expectedUsers.add(user1);
        expectedUsers.add(user2);
    }

    @Test
    @Transactional
    void test_add_valid_User() {
        long initialCount = userRepo.count();
        User createdUser = userRepo.save(expectedUsers.get(0));

        assertEquals(initialCount + 1, userRepo.count());
        assertEquals(expectedUsers.get(0).getFirstName(), createdUser.getFirstName());
        assertEquals(expectedUsers.get(0).getLastName(), createdUser.getLastName());
        assertEquals(expectedUsers.get(0).getUsername(), createdUser.getUsername());
        assertEquals(expectedUsers.get(0).getEmail(), createdUser.getEmail());
        assertEquals(expectedUsers.get(0).getRole(), createdUser.getRole());
        assertEquals(expectedUsers.get(0).getPassword(), createdUser.getPassword());
        assertEquals(expectedUsers.get(0).getContactNumber(), createdUser.getContactNumber());
    }

    @Test
    @Transactional
    void test_find_by_user_id() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        
        Optional<User> foundUser = userRepo.findById(savedUser.getId());
        
        assertTrue(foundUser.isPresent());
        assertEquals(expectedUsers.get(0).getFirstName(), foundUser.get().getFirstName());
        assertEquals(expectedUsers.get(0).getLastName(), foundUser.get().getLastName());
        assertEquals(expectedUsers.get(0).getUsername(), foundUser.get().getUsername());
        assertEquals(expectedUsers.get(0).getEmail(), foundUser.get().getEmail());
    }

    @Test
    @Transactional
    void test_find_by_username() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        
        Optional<User> foundUser = userRepo.findByUsername(savedUser.getUsername());
        
        assertTrue(foundUser.isPresent());
        assertEquals(expectedUsers.get(0).getUsername(), foundUser.get().getUsername());
        assertEquals(expectedUsers.get(0).getFirstName(), foundUser.get().getFirstName());
        assertEquals(expectedUsers.get(0).getLastName(), foundUser.get().getLastName());
    }

    @Test
    @Transactional
    void test_find_all_users() {
        long initialCount = userRepo.count();
        userRepo.save(expectedUsers.get(0));
        userRepo.save(expectedUsers.get(1));
        
        List<User> allUsers = userRepo.findAll();
        
        assertEquals(initialCount + 2, allUsers.size());
    }

    @Test
    @Transactional
    void test_update_user() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        
        // Update the user's first name and role
        savedUser.setFirstName("Updated John");
        savedUser.setRole("ADMIN");
        User updatedUser = userRepo.save(savedUser);
        
        assertEquals("Updated John", updatedUser.getFirstName());
        assertEquals("ADMIN", updatedUser.getRole());
        assertEquals(savedUser.getId(), updatedUser.getId());
        assertEquals(expectedUsers.get(0).getUsername(), updatedUser.getUsername());
    }

    @Test
    @Transactional
    void test_delete_user() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        long initialCount = userRepo.count();
        
        userRepo.deleteById(savedUser.getId());
        
        assertEquals(initialCount - 1, userRepo.count());
        assertTrue(userRepo.findById(savedUser.getId()).isEmpty());
    }

    @Test
    @Transactional
    void test_user_count() {
        long initialCount = userRepo.count();
        userRepo.save(expectedUsers.get(0));
        userRepo.save(expectedUsers.get(1));
        
        long count = userRepo.count();
        
        assertEquals(initialCount + 2, count);
    }

    @Test
    @Transactional
    void test_user_exists() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        
        boolean exists = userRepo.existsById(savedUser.getId());
        
        assertTrue(exists);
    }

    @Test
    @Transactional
    void test_find_by_username_not_found() {
        Optional<User> foundUser = userRepo.findByUsername("nonexistent_user");
        
        assertTrue(foundUser.isEmpty());
    }

    @Test
    @Transactional
    void test_user_creation_timestamps() {
        User createdUser = userRepo.save(expectedUsers.get(0));
        
        assertTrue(createdUser.getCreatedAt() != null);
        assertTrue(createdUser.getUpdatedAt() != null);
        assertEquals(createdUser.getCreatedAt(), createdUser.getUpdatedAt());
    }

    @Test
    @Transactional
    void test_user_update_timestamps() {
        User savedUser = userRepo.save(expectedUsers.get(0));
        Timestamp originalCreatedAt = savedUser.getCreatedAt();
        
        // Update the user
        savedUser.setFirstName("Updated Name");
        User updatedUser = userRepo.save(savedUser);
        
        // Verify createdAt remains the same
        assertEquals(originalCreatedAt, updatedUser.getCreatedAt());
        
        // Verify updatedAt is not null (basic validation)
        assertTrue(updatedUser.getUpdatedAt() != null, "Updated timestamp should not be null");
        
        // Verify the update actually happened
        assertEquals("Updated Name", updatedUser.getFirstName());
    }
}
