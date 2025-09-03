package com.group1.capstone.controller;

import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.exception.PortNotFoundException;
import com.group1.capstone.service.PortService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PortControllerTest {

    @Mock
    private PortService portService;

    @InjectMocks
    private PortController portController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Port testPort;
    private List<Port> testPorts;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(portController).build();
        objectMapper = new ObjectMapper();

        // Create test data
        testPort = new Port();
        testPort.setPortCode("MNL001");
        testPort.setPortLocation("Manila Port");
        testPort.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        testPort.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        testPorts = Arrays.asList(testPort);
    }

    @Test
    void getAllPorts_ShouldReturnPortsList() throws Exception {
        // Given
        when(portService.getAllPorts()).thenReturn(testPorts);

        // When & Then
        mockMvc.perform(get("/api/port"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].portCode").value("MNL001"))
                .andExpect(jsonPath("$[0].portLocation").value("Manila Port"));

        verify(portService, times(1)).getAllPorts();
    }

    @Test
    void getPortById_WithValidId_ShouldReturnPort() throws Exception {
        // Given
        when(portService.getPortById("MNL001")).thenReturn(testPort);

        // When & Then
        mockMvc.perform(get("/api/port/MNL001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.portCode").value("MNL001"))
                .andExpect(jsonPath("$.portLocation").value("Manila Port"));

        verify(portService, times(1)).getPortById("MNL001");
    }

    @Test
    void getPortById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        when(portService.getPortById("INVALID")).thenThrow(new PortNotFoundException("Port not found"));

        // When & Then
        mockMvc.perform(get("/api/port/INVALID"))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(portService, times(1)).getPortById("INVALID");
    }

    @Test
    void getPortCount_ShouldReturnCount() throws Exception {
        // Given
        when(portService.getPortCount()).thenReturn(1L);

        // When & Then
        mockMvc.perform(get("/api/port/count"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(1));

        verify(portService, times(1)).getPortCount();
    }

    @Test
    void addPort_WithValidPort_ShouldReturnCreatedPort() throws Exception {
        // Given
        Port newPort = new Port();
        newPort.setPortCode("SIN001");
        newPort.setPortLocation("Singapore Port");

        when(portService.addPort(any(Port.class))).thenReturn(newPort);

        // When & Then
        mockMvc.perform(post("/api/port")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPort)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.portCode").value("SIN001"))
                .andExpect(jsonPath("$.portLocation").value("Singapore Port"));

        verify(portService, times(1)).addPort(any(Port.class));
    }

    @Test
    void updatePort_WithValidData_ShouldReturnUpdatedPort() throws Exception {
        // Given
        Port updatedPort = new Port();
        updatedPort.setPortLocation("Updated Manila Port");

        when(portService.updatePort(anyString(), any(Port.class))).thenReturn(updatedPort);

        // When & Then
        mockMvc.perform(put("/api/port/MNL001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedPort)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.portLocation").value("Updated Manila Port"));

        verify(portService, times(1)).updatePort("MNL001", updatedPort);
    }

    @Test
    void updatePort_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        Port updatedPort = new Port();
        updatedPort.setPortLocation("Updated Port");

        when(portService.updatePort(anyString(), any(Port.class)))
                .thenThrow(new PortNotFoundException("Port not found"));

        // When & Then
        mockMvc.perform(put("/api/port/INVALID")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedPort)))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(portService, times(1)).updatePort("INVALID", updatedPort);
    }

    @Test
    void deletePort_WithValidId_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(portService).deletePort("MNL001");

        // When & Then
        mockMvc.perform(delete("/api/port/MNL001"))
                .andExpect(status().isNoContent());

        verify(portService, times(1)).deletePort("MNL001");
    }

    @Test
    void deletePort_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Given
        doThrow(new PortNotFoundException("Port not found")).when(portService).deletePort("INVALID");

        // When & Then
        mockMvc.perform(delete("/api/port/INVALID"))
                .andExpect(status().isNotFound()); // Changed from isInternalServerError() to isNotFound()

        verify(portService, times(1)).deletePort("INVALID");
    }

}
