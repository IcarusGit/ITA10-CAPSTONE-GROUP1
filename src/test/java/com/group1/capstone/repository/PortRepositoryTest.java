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

import com.group1.capstone.model.entity.Port;

import jakarta.transaction.Transactional;

@SpringBootTest
public class PortRepositoryTest {
    
    @Autowired
    PortRepository portRepo;

    private List<Port> expectedPorts;

    @BeforeEach
    void setup() {
        expectedPorts = new ArrayList<Port>();
        
        // Create test ports with unique codes to avoid conflicts
        Port port1 = new Port();
        port1.setPortCode("TEST1");
        port1.setPortLocation("Test Port 1");
        
        Port port2 = new Port();
        port2.setPortCode("TEST2");
        port2.setPortLocation("Test Port 2");
        
        expectedPorts.add(port1);
        expectedPorts.add(port2);
    }

    @Test
    @Transactional
    void test_add_valid_Port() {
        long initialCount = portRepo.count();
        Port createdPort = portRepo.save(expectedPorts.get(0));

        assertEquals(initialCount + 1, portRepo.count());
        assertEquals(expectedPorts.get(0).getPortCode(), createdPort.getPortCode());
        assertEquals(expectedPorts.get(0).getPortLocation(), createdPort.getPortLocation());
    }

    @Test
    @Transactional
    void test_find_by_port_code() {
        Port savedPort = portRepo.save(expectedPorts.get(0));
        
        Optional<Port> foundPort = portRepo.findById(savedPort.getPortCode());
        
        assertTrue(foundPort.isPresent());
        assertEquals(expectedPorts.get(0).getPortCode(), foundPort.get().getPortCode());
        assertEquals(expectedPorts.get(0).getPortLocation(), foundPort.get().getPortLocation());
    }

    @Test
    @Transactional
    void test_find_all_ports() {
        long initialCount = portRepo.count();
        portRepo.save(expectedPorts.get(0));
        portRepo.save(expectedPorts.get(1));
        
        List<Port> allPorts = portRepo.findAll();
        
        assertEquals(initialCount + 2, allPorts.size());
    }

    @Test
    @Transactional
    void test_update_port() {
        Port savedPort = portRepo.save(expectedPorts.get(0));
        
        // Update the port location
        savedPort.setPortLocation("Updated Test Port 1");
        Port updatedPort = portRepo.save(savedPort);
        
        assertEquals("Updated Test Port 1", updatedPort.getPortLocation());
        assertEquals(savedPort.getPortCode(), updatedPort.getPortCode());
    }

    @Test
    @Transactional
    void test_delete_port() {
        Port savedPort = portRepo.save(expectedPorts.get(0));
        long initialCount = portRepo.count();
        
        portRepo.deleteById(savedPort.getPortCode());
        
        assertEquals(initialCount - 1, portRepo.count());
        assertTrue(portRepo.findById(savedPort.getPortCode()).isEmpty());
    }

    @Test
    @Transactional
    void test_port_count() {
        long initialCount = portRepo.count();
        portRepo.save(expectedPorts.get(0));
        portRepo.save(expectedPorts.get(1));
        
        long count = portRepo.count();
        
        assertEquals(initialCount + 2, count);
    }

    @Test
    @Transactional
    void test_port_exists() {
        Port savedPort = portRepo.save(expectedPorts.get(0));
        
        boolean exists = portRepo.existsById(savedPort.getPortCode());
        
        assertTrue(exists);
    }
}
