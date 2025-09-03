package com.group1.capstone.service;

import com.group1.capstone.model.entity.TrackingEvent;
import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.exception.TrackingEventNotFoundException;
import com.group1.capstone.repository.TrackingEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackingEventServiceTest {

    @Mock
    private TrackingEventRepository trackingEventRepository;

    @Mock
    private ProducerService producerService;

    @Mock
    private CargoService cargoService;

    @Mock
    private StatusService statusService;

    @InjectMocks
    private TrackingEventService trackingEventService;

    private TrackingEvent testTrackingEvent1;
    private TrackingEvent testTrackingEvent2;
    private List<TrackingEvent> testTrackingEvents;
    private Cargo testCargo;
    private Status testStatus;

    @BeforeEach
    void setUp() {
        // Create test data
        testCargo = new Cargo();
        testCargo.setId(1);
        testCargo.setName("Test Cargo");

        testStatus = new Status();
        testStatus.setId(1);
        testStatus.setStatusCode("ACTIVE");
        testStatus.setStatusType("Active Status");

        testTrackingEvent1 = new TrackingEvent();
        testTrackingEvent1.setId(1);
        testTrackingEvent1.setCargo(testCargo);
        testTrackingEvent1.setStatus(testStatus);
        testTrackingEvent1.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        testTrackingEvent1.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        testTrackingEvent2 = new TrackingEvent();
        testTrackingEvent2.setId(2);
        testTrackingEvent2.setCargo(testCargo);
        testTrackingEvent2.setStatus(testStatus);
        testTrackingEvent2.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        testTrackingEvent2.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        testTrackingEvents = Arrays.asList(testTrackingEvent1, testTrackingEvent2);
    }

    @Test
    void getAllTrackingEvents_ShouldReturnTrackingEventsList() {
        // Given
        when(trackingEventRepository.findAll()).thenReturn(testTrackingEvents);

        // When
        List<TrackingEvent> result = trackingEventService.getAllTrackingEvents();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testTrackingEvents, result);
        verify(trackingEventRepository, times(1)).findAll();
    }

    @Test
    void getTrackingEventById_WithExistingId_ShouldReturnTrackingEvent() {
        // Given
        when(trackingEventRepository.findById(1)).thenReturn(Optional.of(testTrackingEvent1));

        // When
        TrackingEvent result = trackingEventService.getTrackingEventById(1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(testCargo, result.getCargo());
        assertEquals(testStatus, result.getStatus());
        verify(trackingEventRepository, times(1)).findById(1);
    }

    @Test
    void getTrackingEventById_WithNonExistingId_ShouldThrowException() {
        // Given
        when(trackingEventRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(TrackingEventNotFoundException.class, () -> {
            trackingEventService.getTrackingEventById(999);
        }, "Should throw exception when tracking event not found");

        verify(trackingEventRepository, times(1)).findById(999);
    }

    @Test
    void getTrackingEventCount_ShouldReturnCount() {
        // Given
        when(trackingEventRepository.count()).thenReturn(2L);

        // When
        long result = trackingEventService.getTrackingEventCount();

        // Then
        assertEquals(2L, result);
        verify(trackingEventRepository, times(1)).count();
    }

    @Test
    void addTrackingEvent_ShouldSaveAndReturnTrackingEvent() {
        // Given
        when(trackingEventRepository.save(any(TrackingEvent.class))).thenReturn(testTrackingEvent1);
        when(statusService.getStatusById(1)).thenReturn(testStatus);
        when(cargoService.getCargoById(1)).thenReturn(testCargo);

        // When
        TrackingEvent result = trackingEventService.addTrackingEvent(testTrackingEvent1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(trackingEventRepository, times(1)).save(testTrackingEvent1);
        verify(producerService, times(1)).sendMessage(any(TrackingEvent.class), anyString(), anyString(), eq("CREATED"));
    }

    @Test
    void updateTrackingEvent_WithExistingId_ShouldReturnUpdatedTrackingEvent() {
        // Given
        TrackingEvent updatedTrackingEvent = new TrackingEvent();
        updatedTrackingEvent.setCargo(testCargo);
        updatedTrackingEvent.setStatus(testStatus);

        when(trackingEventRepository.findById(1)).thenReturn(Optional.of(testTrackingEvent1));
        when(trackingEventRepository.save(any(TrackingEvent.class))).thenReturn(testTrackingEvent1);

        // When
        TrackingEvent result = trackingEventService.updateTrackingEvent(1, updatedTrackingEvent);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(trackingEventRepository, times(1)).findById(1);
        verify(trackingEventRepository, times(1)).save(testTrackingEvent1);
    }

    @Test
    void updateTrackingEvent_WithNonExistingId_ShouldThrowException() {
        // Given
        TrackingEvent updatedTrackingEvent = new TrackingEvent();
        when(trackingEventRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(TrackingEventNotFoundException.class, () -> {
            trackingEventService.updateTrackingEvent(999, updatedTrackingEvent);
        }, "Should throw exception when tracking event not found");

        verify(trackingEventRepository, times(1)).findById(999);
        verify(trackingEventRepository, never()).save(any(TrackingEvent.class));
    }

    @Test
    void deleteTrackingEvent_WithExistingId_ShouldDeleteTrackingEvent() {
        // Given
        when(trackingEventRepository.existsById(1)).thenReturn(true);
        doNothing().when(trackingEventRepository).deleteById(1);

        // When
        trackingEventService.deleteTrackingEvent(1);

        // Then
        verify(trackingEventRepository, times(1)).existsById(1);
        verify(trackingEventRepository, times(1)).deleteById(1);
    }

    @Test
    void deleteTrackingEvent_WithNonExistingId_ShouldThrowException() {
        // Given
        when(trackingEventRepository.existsById(999)).thenReturn(false);

        // When & Then
        assertThrows(TrackingEventNotFoundException.class, () -> {
            trackingEventService.deleteTrackingEvent(999);
        }, "Should throw exception when tracking event not found");

        verify(trackingEventRepository, times(1)).existsById(999);
        verify(trackingEventRepository, never()).deleteById(anyInt());
    }

    @Test
    void getTrackingEventsByCargoId_ShouldReturnTrackingEventsList() {
        // Given
        when(trackingEventRepository.findByCargoId(1)).thenReturn(testTrackingEvents);

        // When
        List<TrackingEvent> result = trackingEventService.getTrackingEventsByCargoId(1);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testTrackingEvents, result);
        verify(trackingEventRepository, times(1)).findByCargoId(1);
    }

    @Test
    void getTrackingEventsByStatusId_ShouldReturnTrackingEventsList() {
        // Given
        when(trackingEventRepository.findByStatusId(1)).thenReturn(testTrackingEvents);

        // When
        List<TrackingEvent> result = trackingEventService.getTrackingEventsByStatusId(1);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testTrackingEvents, result);
        verify(trackingEventRepository, times(1)).findByStatusId(1);
    }

    @Test
    void getTrackingEventsByStatusIdAndDateRange_ShouldReturnTrackingEventsList() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        when(trackingEventRepository.findByStatusIdAndDateRange(1, startDate, endDate))
                .thenReturn(testTrackingEvents);

        // When
        List<TrackingEvent> result = trackingEventService
                .getTrackingEventsByStatusIdAndDateRange(1, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testTrackingEvents, result);
        verify(trackingEventRepository, times(1)).findByStatusIdAndDateRange(1, startDate, endDate);
    }

    @Test
    void convertTrackingEventValues_ShouldReturnConvertedValues() {
        // Given
        when(statusService.getStatusById(1)).thenReturn(testStatus);
        when(cargoService.getCargoById(1)).thenReturn(testCargo);

        // When
        List<String> result = trackingEventService.convertTrackingEventValues(1, 1);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Active Status", result.get(0));
        assertEquals("Test Cargo", result.get(1));
        verify(statusService, times(1)).getStatusById(1);
        verify(cargoService, times(1)).getCargoById(1);
    }
}
