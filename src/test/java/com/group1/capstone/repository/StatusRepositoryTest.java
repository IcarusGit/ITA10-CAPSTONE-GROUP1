package com.group1.capstone.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.group1.capstone.model.entity.Status;

import jakarta.transaction.Transactional;

@SpringBootTest
public class StatusRepositoryTest {
    
    @Autowired
    StatusRepository statusRepo;

    private List<Status> expectedStatuses;

    @BeforeEach
    void setup() {
        expectedStatuses = new ArrayList<Status>();
        
        // Create test statuses with unique codes to avoid conflicts
        Status status1 = new Status();
        status1.setStatusCode("TEST1");
        status1.setStatusType("Test Status Type 1");
        
        Status status2 = new Status();
        status2.setStatusCode("TEST2");
        status2.setStatusType("Test Status Type 2");
        
        expectedStatuses.add(status1);
        expectedStatuses.add(status2);
    }

    @Test
    @Transactional
    void test_add_valid_Status() {
        long initialCount = statusRepo.count();
        Status createdStatus = statusRepo.save(expectedStatuses.get(0));

        assertEquals(initialCount + 1, statusRepo.count());
        assertEquals(expectedStatuses.get(0).getStatusCode(), createdStatus.getStatusCode());
        assertEquals(expectedStatuses.get(0).getStatusType(), createdStatus.getStatusType());
    }

    @Test
    @Transactional
    void test_find_by_status_id() {
        Status savedStatus = statusRepo.save(expectedStatuses.get(0));
        
        Optional<Status> foundStatus = statusRepo.findById(savedStatus.getId());
        
        assertTrue(foundStatus.isPresent());
        assertEquals(expectedStatuses.get(0).getStatusCode(), foundStatus.get().getStatusCode());
        assertEquals(expectedStatuses.get(0).getStatusType(), foundStatus.get().getStatusType());
    }

    @Test
    @Transactional
    void test_find_all_statuses() {
        long initialCount = statusRepo.count();
        statusRepo.save(expectedStatuses.get(0));
        statusRepo.save(expectedStatuses.get(1));
        
        List<Status> allStatuses = statusRepo.findAll();
        
        assertEquals(initialCount + 2, allStatuses.size());
    }

    @Test
    @Transactional
    void test_update_status() {
        Status savedStatus = statusRepo.save(expectedStatuses.get(0));
        
        // Update the status type
        savedStatus.setStatusType("Updated Test Status Type 1");
        Status updatedStatus = statusRepo.save(savedStatus);
        
        assertEquals("Updated Test Status Type 1", updatedStatus.getStatusType());
        assertEquals(savedStatus.getId(), updatedStatus.getId());
    }

    @Test
    @Transactional
    void test_delete_status() {
        Status savedStatus = statusRepo.save(expectedStatuses.get(0));
        long initialCount = statusRepo.count();
        
        statusRepo.deleteById(savedStatus.getId());
        
        assertEquals(initialCount - 1, statusRepo.count());
        assertTrue(statusRepo.findById(savedStatus.getId()).isEmpty());
    }

    @Test
    @Transactional
    void test_status_count() {
        long initialCount = statusRepo.count();
        statusRepo.save(expectedStatuses.get(0));
        statusRepo.save(expectedStatuses.get(1));
        
        long count = statusRepo.count();
        
        assertEquals(initialCount + 2, count);
    }

    @Test
    @Transactional
    void test_status_exists() {
        Status savedStatus = statusRepo.save(expectedStatuses.get(0));
        
        boolean exists = statusRepo.existsById(savedStatus.getId());
        
        assertTrue(exists);
    }
}
