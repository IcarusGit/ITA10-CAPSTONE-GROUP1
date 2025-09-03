package com.group1.capstone.controller;

import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.exception.StatusNotFoundException;
import com.group1.capstone.service.StatusService;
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
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StatusControllerTest {

    @Mock
    private StatusService statusService;

    @InjectMocks
    private StatusController statusController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Status testStatus;
    private List<Status> testStatuses;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(statusController).build();
        objectMapper = new ObjectMapper();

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
    void getAllStatus_ShouldReturnStatusList() throws Exception {
        // Given
        when(statusService.getAllStatus()).thenReturn(testStatuses);

        // When & Then
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].statusCode").value("ACTIVE"))
                .andExpect(jsonPath("$[0].statusType").value("Active Status"));

        verify(statusService, times(1)).getAllStatus();
    }

    @Test
    void getStatusById_WithValidId_ShouldReturnStatus() throws Exception {
        // Given
        when(statusService.getStatusById(1)).thenReturn(testStatus);

        // When & Then
        mockMvc.perform(get("/api/status/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statusCode").value("ACTIVE"))
                .andExpect(jsonPath("$.statusType").value("Active Status"));

        verify(statusService, times(1)).getStatusById(1);
    }

    @Test
    void getStatusById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        when(statusService.getStatusById(999)).thenThrow(new StatusNotFoundException("Status not found"));

        // When & Then
        mockMvc.perform(get("/api/status/999"))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(statusService, times(1)).getStatusById(999);
    }

    @Test
    void getStatusCount_ShouldReturnCount() throws Exception {
        // Given
        when(statusService.getStatusCount()).thenReturn(5L);

        // When & Then
        mockMvc.perform(get("/api/status/count"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(5));

        verify(statusService, times(1)).getStatusCount();
    }

    @Test
    void addStatus_WithValidStatus_ShouldReturnCreatedStatus() throws Exception {
        // Given
        Status newStatus = new Status();
        newStatus.setStatusCode("PENDING");
        newStatus.setStatusType("Pending Status");

        when(statusService.addStatus(any(Status.class))).thenReturn(newStatus);

        // When & Then
        mockMvc.perform(post("/api/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStatus)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statusCode").value("PENDING"))
                .andExpect(jsonPath("$.statusType").value("Pending Status"));

        verify(statusService, times(1)).addStatus(any(Status.class));
    }

    @Test
    void updateStatus_WithValidData_ShouldReturnUpdatedStatus() throws Exception {
        // Given
        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType("Completed Status");

        when(statusService.updateStatus(anyInt(), any(Status.class))).thenReturn(updatedStatus);

        // When & Then
        mockMvc.perform(put("/api/status/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStatus)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statusCode").value("COMPLETED"))
                .andExpect(jsonPath("$.statusType").value("Completed Status"));

        verify(statusService, times(1)).updateStatus(1, updatedStatus);
    }

    @Test
    void updateStatus_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        Status updatedStatus = new Status();
        updatedStatus.setStatusCode("COMPLETED");
        updatedStatus.setStatusType("Completed Status");

        when(statusService.updateStatus(anyInt(), any(Status.class)))
                .thenThrow(new StatusNotFoundException("Status not found"));

        // When & Then
        mockMvc.perform(put("/api/status/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStatus)))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(statusService, times(1)).updateStatus(999, updatedStatus);
    }

    @Test
    void deleteStatus_WithValidId_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(statusService).deleteStatus(1);

        // When & Then
        mockMvc.perform(delete("/api/status/1"))
                .andExpect(status().isNoContent());

        verify(statusService, times(1)).deleteStatus(1);
    }

    @Test
    void deleteStatus_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        doThrow(new StatusNotFoundException("Status not found")).when(statusService).deleteStatus(999);

        // When & Then
        mockMvc.perform(delete("/api/status/999"))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(statusService, times(1)).deleteStatus(999);
    }

}
