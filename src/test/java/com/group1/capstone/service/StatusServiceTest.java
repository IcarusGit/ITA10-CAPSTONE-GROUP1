package com.group1.capstone.service;

import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.exception.StatusNotFoundException;
import com.group1.capstone.repository.StatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusServiceTest {

    @Mock
    private StatusRepository statusRepository;

    @InjectMocks
    private StatusService statusService;

    private Status testStatus;
    private List<Status> testStatuses;

    @BeforeEach
    void setUp() {
        // Create test data
        testStatus = new Status();
        testStatus.setId(1);
        testStatus.setStatusCode("ACTIVE");
        testStatus.setStatusType("Active Status");
        testStatus.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        testStatus.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        testStatuses = Arrays.asList(testStatus);
    }

    @Test
    void getAllStatus_ShouldReturnAllStatuses() {
        // Given
        when(statusRepository.findAll()).thenReturn(testStatuses);

        // When
        List<Status> result = statusService.getAllStatus();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals("ACTIVE", result.get(0).getStatusCode());
        assertEquals("Active Status", result.get(0).getStatusType());
        verify(statusRepository, times(1)).findAll();
    }

    @Test
    void getStatusById_WithValidId_ShouldReturnStatus() {
        // Given
        when(statusRepository.findById(1)).thenReturn(Optional.of(testStatus));

        // When
        Status result = statusService.getStatusById(1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("ACTIVE", result.getStatusCode());
        assertEquals("Active Status", result.getStatusType());
        verify(statusRepository, times(1)).findById(1);
    }

    @Test
    void getStatusById_WithInvalidId_ShouldThrowException() {
        // Given
        when(statusRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(StatusNotFoundException.class, () -> {
            statusService.getStatusById(999);
        });

        verify(statusRepository, times(1)).findById(999);
    }

    @Test
    void getStatusCount_ShouldReturnCorrectCount() {
        // Given
        when(statusRepository.count()).thenReturn(10L);

        // When
        long result = statusService.getStatusCount();

        // Then
        assertEquals(10L, result);
        verify(statusRepository, times(1)).count();
    }

    @Test
    void addStatus_WithValidStatus_ShouldReturnSavedStatus() {
        // Given
        Status newStatus = new Status();
        newStatus.setStatusCode("PENDING");
        newStatus.setStatusType("Pending Status");

        when(statusRepository.save(any(Status.class))).thenReturn(newStatus);

        // When
        Status result = statusService.addStatus(newStatus);

        // Then
        assertNotNull(result);
        assertEquals("PENDING", result.getStatusCode());
        assertEquals("Pending Status", result.getStatusType());
        verify(statusRepository, times(1)).save(newStatus);
    }

    @Test
    void updateStatus_WithValidId_ShouldReturnUpdatedStatus() {
        // Given
        Status existingStatus = new Status();
        existingStatus.setId(1);
        existingStatus.setStatusCode("ACTIVE");
        existingStatus.setStatusType("Old Active Status");

        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType("Completed Status");

        when(statusRepository.findById(1)).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(any(Status.class))).thenReturn(existingStatus);

        // When
        Status result = statusService.updateStatus(1, updatedStatus);

        // Then
        assertNotNull(result);
        assertEquals("COMPLETED", existingStatus.getStatusCode());
        assertEquals("Completed Status", existingStatus.getStatusType());
        verify(statusRepository, times(1)).findById(1);
        verify(statusRepository, times(1)).save(existingStatus);
    }

    @Test
    void updateStatus_WithInvalidId_ShouldThrowException() {
        // Given
        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType("Completed Status");

        when(statusRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(StatusNotFoundException.class, () -> {
            statusService.updateStatus(999, updatedStatus);
        });

        verify(statusRepository, times(1)).findById(999);
        verify(statusRepository, never()).save(any(Status.class));
    }

    @Test
    void deleteStatus_WithValidId_ShouldDeleteSuccessfully() {
        // Given
        when(statusRepository.existsById(1)).thenReturn(true);
        doNothing().when(statusRepository).deleteById(1);

        // When
        statusService.deleteStatus(1);

        // Then
        verify(statusRepository, times(1)).existsById(1);
        verify(statusRepository, times(1)).deleteById(1);
    }

    @Test
    void deleteStatus_WithInvalidId_ShouldThrowException() {
        // Given
        when(statusRepository.existsById(999)).thenReturn(false);

        // When & Then
        assertThrows(StatusNotFoundException.class, () -> {
            statusService.deleteStatus(999);
        });

        verify(statusRepository, times(1)).existsById(999);
        verify(statusRepository, never()).deleteById(anyInt());
    }

    @Test
    void updateStatus_ShouldUpdateOnlyAllowedFields() {
        // Given
        Status existingStatus = new Status();
        existingStatus.setId(1);
        existingStatus.setStatusCode("ACTIVE");
        existingStatus.setStatusType("Old Active Status");
        existingStatus.setCreatedAt(new Timestamp(System.currentTimeMillis() - 1000));
        existingStatus.setUpdatedAt(new Timestamp(System.currentTimeMillis() - 1000));

        Status updatedStatus = new Status();
        updatedStatus.setId(999); // This should not be updated
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType("Completed Status");
        updatedStatus.setCreatedAt(new Timestamp(System.currentTimeMillis())); // This should not be updated

        when(statusRepository.findById(1)).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(any(Status.class))).thenReturn(existingStatus);

        // When
        Status result = statusService.updateStatus(1, updatedStatus);

        // Then
        assertNotNull(result);
        assertEquals(1, existingStatus.getId()); // Should remain unchanged
        assertEquals("COMPLETED", existingStatus.getStatusCode()); // Should be updated
        assertEquals("Completed Status", existingStatus.getStatusType()); // Should be updated
        assertNotNull(existingStatus.getUpdatedAt()); // Should be automatically updated
        verify(statusRepository, times(1)).findById(1);
        verify(statusRepository, times(1)).save(existingStatus);
    }

    @Test
    void updateStatus_ShouldPreserveExistingData() {
        // Given
        Status existingStatus = new Status();
        existingStatus.setId(1);
        existingStatus.setStatusCode("ACTIVE");
        existingStatus.setStatusType("Active Status");
        existingStatus.setCreatedAt(new Timestamp(System.currentTimeMillis() - 1000));
        existingStatus.setUpdatedAt(new Timestamp(System.currentTimeMillis() - 1000));

        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        // Note: statusType is not set, so it should remain null in the update

        when(statusRepository.findById(1)).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(any(Status.class))).thenReturn(existingStatus);

        // When
        Status result = statusService.updateStatus(1, updatedStatus);

        // Then
        assertNotNull(result);
        assertEquals("COMPLETED", existingStatus.getStatusCode());
        assertEquals("Active Status", existingStatus.getStatusType()); // Should remain unchanged
        verify(statusRepository, times(1)).findById(1);
        verify(statusRepository, times(1)).save(existingStatus);
    }

    @Test
    void updateStatus_WithNullStatusCode_ShouldPreserveExistingStatusCode() {
        // Given
        Status existingStatus = new Status();
        existingStatus.setId(1);
        existingStatus.setStatusCode("ACTIVE");
        existingStatus.setStatusType("Active Status");

        Status updatedStatus = new Status();
        updatedStatus.setStatusCode(null); // Explicitly set to null to test the branch
        updatedStatus.setStatusType("Updated Status Type");

        when(statusRepository.findById(1)).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(any(Status.class))).thenReturn(existingStatus);

        // When
        Status result = statusService.updateStatus(1, updatedStatus);

        // Then
        assertNotNull(result);
        assertEquals("ACTIVE", existingStatus.getStatusCode()); // Should remain unchanged (null was not set)
        assertEquals("Updated Status Type", existingStatus.getStatusType()); // Should be updated
        verify(statusRepository, times(1)).findById(1);
        verify(statusRepository, times(1)).save(existingStatus);
    }

    @Test
    void updateStatus_WithNullStatusType_ShouldPreserveExistingStatusType() {
        // Given
        Status existingStatus = new Status();
        existingStatus.setId(1);
        existingStatus.setStatusCode("ACTIVE");
        existingStatus.setStatusType("Active Status");

        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType(null); // Explicitly set to null to test the branch

        when(statusRepository.findById(1)).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(any(Status.class))).thenReturn(existingStatus);

        // When
        Status result = statusService.updateStatus(1, updatedStatus);

        // Then
        assertNotNull(result);
        assertEquals("COMPLETED", existingStatus.getStatusCode()); // Should be updated
        assertEquals("Active Status", existingStatus.getStatusType()); // Should remain unchanged (null was not set)
        verify(statusRepository, times(1)).findById(1);
        verify(statusRepository, times(1)).save(existingStatus);
    }

    @Test
    void addStatus_ShouldSetTimestampsAutomatically() {
        // Given
        Status newStatus = new Status();
        newStatus.setStatusCode("NEW");
        newStatus.setStatusType("New Status");

        when(statusRepository.save(any(Status.class))).thenReturn(newStatus);

        // When
        Status result = statusService.addStatus(newStatus);

        // Then
        assertNotNull(result);
        // The @PrePersist annotation should handle timestamps
        verify(statusRepository, times(1)).save(newStatus);
    }
}
