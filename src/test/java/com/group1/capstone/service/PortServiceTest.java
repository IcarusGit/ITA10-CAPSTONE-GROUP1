package com.group1.capstone.service;

import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.exception.PortNotFoundException;
import com.group1.capstone.repository.PortRepository;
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
class PortServiceTest {

    @Mock
    private PortRepository portRepository;

    @InjectMocks
    private PortService portService;

    private Port testPort;
    private List<Port> testPorts;

    @BeforeEach
    void setUp() {
        // Create test data
        testPort = new Port();
        testPort.setPortCode("MNL001");
        testPort.setPortLocation("Manila Port");
        testPort.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        testPort.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        testPorts = Arrays.asList(testPort);
    }

    @Test
    void getAllPorts_ShouldReturnAllPorts() {
        // Given
        when(portRepository.findAll()).thenReturn(testPorts);

        // When
        List<Port> result = portService.getAllPorts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("MNL001", result.get(0).getPortCode());
        assertEquals("Manila Port", result.get(0).getPortLocation());
        verify(portRepository, times(1)).findAll();
    }

    @Test
    void getPortById_WithValidId_ShouldReturnPort() {
        // Given
        when(portRepository.findById("MNL001")).thenReturn(Optional.of(testPort));

        // When
        Port result = portService.getPortById("MNL001");

        // Then
        assertNotNull(result);
        assertEquals("MNL001", result.getPortCode());
        assertEquals("Manila Port", result.getPortLocation());
        verify(portRepository, times(1)).findById("MNL001");
    }

    @Test
    void getPortById_WithInvalidId_ShouldThrowException() {
        // Given
        when(portRepository.findById("INVALID")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PortNotFoundException.class, () -> {
            portService.getPortById("INVALID");
        });

        verify(portRepository, times(1)).findById("INVALID");
    }

    @Test
    void getPortCount_ShouldReturnCorrectCount() {
        // Given
        when(portRepository.count()).thenReturn(5L);

        // When
        long result = portService.getPortCount();

        // Then
        assertEquals(5L, result);
        verify(portRepository, times(1)).count();
    }

    @Test
    void addPort_WithValidPort_ShouldReturnSavedPort() {
        // Given
        Port newPort = new Port();
        newPort.setPortCode("SIN001");
        newPort.setPortLocation("Singapore Port");

        when(portRepository.save(any(Port.class))).thenReturn(newPort);

        // When
        Port result = portService.addPort(newPort);

        // Then
        assertNotNull(result);
        assertEquals("SIN001", result.getPortCode());
        assertEquals("Singapore Port", result.getPortLocation());
        verify(portRepository, times(1)).save(newPort);
    }

    @Test
    void updatePort_WithValidId_ShouldReturnUpdatedPort() {
        // Given
        Port existingPort = new Port();
        existingPort.setPortCode("MNL001");
        existingPort.setPortLocation("Old Manila Port");

        Port updatedPort = new Port();
        updatedPort.setPortLocation("New Manila Port");

        when(portRepository.findById("MNL001")).thenReturn(Optional.of(existingPort));
        when(portRepository.save(any(Port.class))).thenReturn(existingPort);

        // When
        Port result = portService.updatePort("MNL001", updatedPort);

        // Then
        assertNotNull(result);
        assertEquals("New Manila Port", existingPort.getPortLocation());
        verify(portRepository, times(1)).findById("MNL001");
        verify(portRepository, times(1)).save(existingPort);
    }

    @Test
    void updatePort_WithInvalidId_ShouldThrowException() {
        // Given
        Port updatedPort = new Port();
        updatedPort.setPortLocation("New Port");

        when(portRepository.findById("INVALID")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PortNotFoundException.class, () -> {
            portService.updatePort("INVALID", updatedPort);
        });

        verify(portRepository, times(1)).findById("INVALID");
        verify(portRepository, never()).save(any(Port.class));
    }

    @Test
    void deletePort_WithValidId_ShouldDeleteSuccessfully() {
        // Given
        when(portRepository.existsById("MNL001")).thenReturn(true);
        doNothing().when(portRepository).deleteById("MNL001");

        // When
        portService.deletePort("MNL001");

        // Then
        verify(portRepository, times(1)).existsById("MNL001");
        verify(portRepository, times(1)).deleteById("MNL001");
    }

    @Test
    void deletePort_WithInvalidId_ShouldThrowException() {
        // Given
        when(portRepository.existsById("INVALID")).thenReturn(false);

        // When & Then
        assertThrows(PortNotFoundException.class, () -> {
            portService.deletePort("INVALID");
        });

        verify(portRepository, times(1)).existsById("INVALID");
        verify(portRepository, never()).deleteById(anyString());
    }

    @Test
    void updatePort_ShouldUpdateOnlyAllowedFields() {
        // Given
        Port existingPort = new Port();
        existingPort.setPortCode("MNL001");
        existingPort.setPortLocation("Old Manila Port");
        existingPort.setCreatedAt(new Timestamp(System.currentTimeMillis() - 1000));
        existingPort.setUpdatedAt(new Timestamp(System.currentTimeMillis() - 1000));

        Port updatedPort = new Port();
        updatedPort.setPortCode("SIN001"); // This should not be updated
        updatedPort.setPortLocation("New Manila Port");
        updatedPort.setCreatedAt(new Timestamp(System.currentTimeMillis())); // This should not be updated

        when(portRepository.findById("MNL001")).thenReturn(Optional.of(existingPort));
        when(portRepository.save(any(Port.class))).thenReturn(existingPort);

        // When
        Port result = portService.updatePort("MNL001", updatedPort);

        // Then
        assertNotNull(result);
        assertEquals("MNL001", existingPort.getPortCode()); // Should remain unchanged
        assertEquals("New Manila Port", existingPort.getPortLocation()); // Should be updated
        assertNotNull(existingPort.getUpdatedAt()); // Should be automatically updated
        verify(portRepository, times(1)).findById("MNL001");
        verify(portRepository, times(1)).save(existingPort);
    }

    @Test
    void updatePort_WithNullPortLocation_ShouldPreserveExistingPortLocation() {
        // Given
        Port existingPort = new Port();
        existingPort.setPortCode("MNL001");
        existingPort.setPortLocation("Old Manila Port");

        Port updatedPort = new Port();
        updatedPort.setPortLocation(null); // Explicitly set to null to test the branch

        when(portRepository.findById("MNL001")).thenReturn(Optional.of(existingPort));
        when(portRepository.save(any(Port.class))).thenReturn(existingPort);

        // When
        Port result = portService.updatePort("MNL001", updatedPort);

        // Then
        assertNotNull(result);
        assertEquals("Old Manila Port", existingPort.getPortLocation()); // Should remain unchanged (null was not set)
        verify(portRepository, times(1)).findById("MNL001");
        verify(portRepository, times(1)).save(existingPort);
    }
}
