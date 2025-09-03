package com.group1.capstone.controller;

import com.group1.capstone.model.entity.TrackingEvent;
import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.exception.TrackingEventNotFoundException;
import com.group1.capstone.service.TrackingEventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrackingEventControllerTest {

    @Mock
    private TrackingEventService trackingEventService;

    @InjectMocks
    private TrackingEventController trackingEventController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private TrackingEvent testTrackingEvent1;
    private TrackingEvent testTrackingEvent2;
    private List<TrackingEvent> testTrackingEvents;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(trackingEventController).build();
        objectMapper = new ObjectMapper();

        // Create test data
        Cargo testCargo = new Cargo();
        testCargo.setId(1);
        testCargo.setName("Test Cargo");

        Status testStatus = new Status();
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
    void getAllTrackingEvents_ShouldReturnTrackingEventsList() throws Exception {
        // Given
        when(trackingEventService.getAllTrackingEvents()).thenReturn(testTrackingEvents);

        // When & Then
        mockMvc.perform(get("/api/tracking-event"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(trackingEventService, times(1)).getAllTrackingEvents();
    }

    @Test
    void getTrackingEventById_WithValidId_ShouldReturnTrackingEvent() throws Exception {
        // Given
        when(trackingEventService.getTrackingEventById(1)).thenReturn(testTrackingEvent1);

        // When & Then
        mockMvc.perform(get("/api/tracking-event/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cargo.id").value(1))
                .andExpect(jsonPath("$.status.id").value(1));

        verify(trackingEventService, times(1)).getTrackingEventById(1);
    }

    @Test
    void getTrackingEventById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        when(trackingEventService.getTrackingEventById(999))
                .thenThrow(new TrackingEventNotFoundException("Tracking Event not found"));

        // When & Then
        mockMvc.perform(get("/api/tracking-event/999"))
                .andExpect(status().isNotFound());

        verify(trackingEventService, times(1)).getTrackingEventById(999);
    }

    @Test
    void getTrackingEventCount_ShouldReturnCount() throws Exception {
        // Given
        when(trackingEventService.getTrackingEventCount()).thenReturn(2L);

        // When & Then
        mockMvc.perform(get("/api/tracking-event/count"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(2));

        verify(trackingEventService, times(1)).getTrackingEventCount();
    }

    @Test
    void addTrackingEvent_WithValidTrackingEvent_ShouldReturnCreatedTrackingEvent() throws Exception {
        // Given
        when(trackingEventService.addTrackingEvent(any(TrackingEvent.class))).thenReturn(testTrackingEvent1);

        // When & Then
        mockMvc.perform(post("/api/tracking-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTrackingEvent1)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));

        verify(trackingEventService, times(1)).addTrackingEvent(any(TrackingEvent.class));
    }

    @Test
    void updateTrackingEvent_WithValidData_ShouldReturnUpdatedTrackingEvent() throws Exception {
        // Given
        TrackingEvent updatedTrackingEvent = new TrackingEvent();
        updatedTrackingEvent.setId(1);
        updatedTrackingEvent.setCargo(testTrackingEvent1.getCargo());
        updatedTrackingEvent.setStatus(testTrackingEvent1.getStatus());

        when(trackingEventService.updateTrackingEvent(eq(1), any(TrackingEvent.class)))
                .thenReturn(updatedTrackingEvent);

        // When & Then
        mockMvc.perform(put("/api/tracking-event/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTrackingEvent)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));

        verify(trackingEventService, times(1)).updateTrackingEvent(eq(1), any(TrackingEvent.class));
    }

    @Test
    void updateTrackingEvent_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        TrackingEvent updatedTrackingEvent = new TrackingEvent();
        when(trackingEventService.updateTrackingEvent(eq(999), any(TrackingEvent.class)))
                .thenThrow(new TrackingEventNotFoundException("Tracking Event not found"));

        // When & Then
        mockMvc.perform(put("/api/tracking-event/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTrackingEvent)))
                .andExpect(status().isNotFound());

        verify(trackingEventService, times(1)).updateTrackingEvent(eq(999), any(TrackingEvent.class));
    }

    @Test
    void deleteTrackingEvent_WithValidId_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(trackingEventService).deleteTrackingEvent(1);

        // When & Then
        mockMvc.perform(delete("/api/tracking-event/1"))
                .andExpect(status().isNoContent());

        verify(trackingEventService, times(1)).deleteTrackingEvent(1);
    }

    @Test
    void deleteTrackingEvent_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        doThrow(new TrackingEventNotFoundException("Tracking Event not found"))
                .when(trackingEventService).deleteTrackingEvent(999);

        // When & Then
        mockMvc.perform(delete("/api/tracking-event/999"))
                .andExpect(status().isNotFound());

        verify(trackingEventService, times(1)).deleteTrackingEvent(999);
    }

    @Test
    void getTrackingEventsByCargoId_ShouldReturnTrackingEventsList() throws Exception {
        // Given
        when(trackingEventService.getTrackingEventsByCargoId(1)).thenReturn(testTrackingEvents);

        // When & Then
        mockMvc.perform(get("/api/tracking-event/cargo/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(trackingEventService, times(1)).getTrackingEventsByCargoId(1);
    }

    @Test
    void getTrackingEventsByStatusId_ShouldReturnTrackingEventsList() throws Exception {
        // Given
        when(trackingEventService.getTrackingEventsByStatusId(1)).thenReturn(testTrackingEvents);

        // When & Then
        mockMvc.perform(get("/api/tracking-event/status/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(trackingEventService, times(1)).getTrackingEventsByStatusId(1);
    }

    @Test
    void getTrackingEventsByStatusIdAndDateRange_ShouldReturnTrackingEventsList() throws Exception {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        when(trackingEventService.getTrackingEventsByStatusIdAndDateRange(eq(1), eq(startDate), eq(endDate)))
                .thenReturn(testTrackingEvents);

        // When & Then
        mockMvc.perform(get("/api/tracking-event/status/1/date-range")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(trackingEventService, times(1))
                .getTrackingEventsByStatusIdAndDateRange(eq(1), eq(startDate), eq(endDate));
    }
}
