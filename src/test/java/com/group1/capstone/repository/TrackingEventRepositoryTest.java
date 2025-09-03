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

import com.group1.capstone.model.entity.TrackingEvent;
import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.entity.User;
import com.group1.capstone.repository.CargoRepository;
import com.group1.capstone.repository.StatusRepository;
import com.group1.capstone.repository.PortRepository;
import com.group1.capstone.repository.UserRepository;

import jakarta.transaction.Transactional;

@SpringBootTest
public class TrackingEventRepositoryTest {
    
    @Autowired
    TrackingEventRepository trackingEventRepo;
    
    @Autowired
    CargoRepository cargoRepo;
    
    @Autowired
    StatusRepository statusRepo;
    
    @Autowired
    PortRepository portRepo;
    
    @Autowired
    UserRepository userRepo;

    private List<TrackingEvent> expectedTrackingEvents;
    private Cargo testCargo;
    private Status testStatus;
    private Port testOriginPort;
    private Port testDestPort;
    private User testShipper;
    private User testConsignee;

    @BeforeEach
    void setup() {
        // Create test data for related entities
        createTestEntities();
        
        expectedTrackingEvents = new ArrayList<TrackingEvent>();
        
        // Create test tracking events
        TrackingEvent event1 = new TrackingEvent();
        event1.setCargo(testCargo);
        event1.setStatus(testStatus);
        
        TrackingEvent event2 = new TrackingEvent();
        event2.setCargo(testCargo);
        event2.setStatus(testStatus);
        
        expectedTrackingEvents.add(event1);
        expectedTrackingEvents.add(event2);
    }
    
    private void createTestEntities() {
        // Create test ports
        testOriginPort = new Port();
        testOriginPort.setPortCode("TEST1");
        testOriginPort.setPortLocation("Test Origin Port");
        testOriginPort = portRepo.save(testOriginPort);
        
        testDestPort = new Port();
        testDestPort.setPortCode("TEST2");
        testDestPort.setPortLocation("Test Destination Port");
        testDestPort = portRepo.save(testDestPort);
        
        // Create test users
        testShipper = new User();
        testShipper.setUsername("testshipper");
        testShipper.setPassword("password");
        testShipper.setFirstName("Test");
        testShipper.setLastName("Shipper");
        testShipper.setEmail("shipper@test.com");
        testShipper.setRole("USER");
        testShipper.setContactNumber("1234567890");
        testShipper = userRepo.save(testShipper);
        
        testConsignee = new User();
        testConsignee.setUsername("testconsignee");
        testConsignee.setPassword("password");
        testConsignee.setFirstName("Test");
        testConsignee.setLastName("Consignee");
        testConsignee.setEmail("consignee@test.com");
        testConsignee.setRole("USER");
        testConsignee.setContactNumber("0987654321");
        testConsignee = userRepo.save(testConsignee);
        
        // Create test status
        testStatus = new Status();
        testStatus.setStatusCode("TEST");
        testStatus.setStatusType("Test Status Type");
        testStatus = statusRepo.save(testStatus);
        
        // Create test cargo
        testCargo = new Cargo();
        testCargo.setName("Test Cargo");
        testCargo.setDescriptions("Test Cargo Description");
        testCargo.setWeight(100.0f);
        testCargo.setOrigin(testOriginPort);
        testCargo.setDestination(testDestPort);
        testCargo.setShipper(testShipper);
        testCargo.setConsignee(testConsignee);
        testCargo.setStatus(testStatus);
        testCargo = cargoRepo.save(testCargo);
    }

    @Test
    @Transactional
    void test_add_valid_TrackingEvent() {
        long initialCount = trackingEventRepo.count();
        TrackingEvent createdEvent = trackingEventRepo.save(expectedTrackingEvents.get(0));

        assertEquals(initialCount + 1, trackingEventRepo.count());
        assertEquals(expectedTrackingEvents.get(0).getCargo().getId(), createdEvent.getCargo().getId());
        assertEquals(expectedTrackingEvents.get(0).getStatus().getId(), createdEvent.getStatus().getId());
    }

    @Test
    @Transactional
    void test_find_by_tracking_event_id() {
        TrackingEvent savedEvent = trackingEventRepo.save(expectedTrackingEvents.get(0));
        
        Optional<TrackingEvent> foundEvent = trackingEventRepo.findById(savedEvent.getId());
        
        assertTrue(foundEvent.isPresent());
        assertEquals(expectedTrackingEvents.get(0).getCargo().getId(), foundEvent.get().getCargo().getId());
        assertEquals(expectedTrackingEvents.get(0).getStatus().getId(), foundEvent.get().getStatus().getId());
    }

    @Test
    @Transactional
    void test_find_all_tracking_events() {
        long initialCount = trackingEventRepo.count();
        trackingEventRepo.save(expectedTrackingEvents.get(0));
        trackingEventRepo.save(expectedTrackingEvents.get(1));
        
        List<TrackingEvent> allEvents = trackingEventRepo.findAll();
        
        assertEquals(initialCount + 2, allEvents.size());
    }

    @Test
    @Transactional
    void test_find_by_cargo_id() {
        trackingEventRepo.save(expectedTrackingEvents.get(0));
        trackingEventRepo.save(expectedTrackingEvents.get(1));
        
        List<TrackingEvent> eventsByCargo = trackingEventRepo.findByCargoId(testCargo.getId());
        
        assertEquals(2, eventsByCargo.size());
        assertTrue(eventsByCargo.stream().allMatch(event -> event.getCargo().getId() == testCargo.getId()));
    }

    @Test
    @Transactional
    void test_find_by_status_id() {
        trackingEventRepo.save(expectedTrackingEvents.get(0));
        trackingEventRepo.save(expectedTrackingEvents.get(1));
        
        List<TrackingEvent> eventsByStatus = trackingEventRepo.findByStatusId(testStatus.getId());
        
        assertEquals(2, eventsByStatus.size());
        assertTrue(eventsByStatus.stream().allMatch(event -> event.getStatus().getId() == testStatus.getId()));
    }

    @Test
    @Transactional
    void test_update_tracking_event() {
        TrackingEvent savedEvent = trackingEventRepo.save(expectedTrackingEvents.get(0));
        
        // Create a new status for update
        Status newStatus = new Status();
        newStatus.setStatusCode("NEW");
        newStatus.setStatusType("New Status Type");
        newStatus = statusRepo.save(newStatus);
        
        // Update the status
        savedEvent.setStatus(newStatus);
        TrackingEvent updatedEvent = trackingEventRepo.save(savedEvent);
        
        assertEquals(newStatus.getId(), updatedEvent.getStatus().getId());
        assertEquals(savedEvent.getId(), updatedEvent.getId());
    }

    @Test
    @Transactional
    void test_delete_tracking_event() {
        TrackingEvent savedEvent = trackingEventRepo.save(expectedTrackingEvents.get(0));
        long initialCount = trackingEventRepo.count();
        
        trackingEventRepo.deleteById(savedEvent.getId());
        
        assertEquals(initialCount - 1, trackingEventRepo.count());
        assertTrue(trackingEventRepo.findById(savedEvent.getId()).isEmpty());
    }

    @Test
    @Transactional
    void test_tracking_event_count() {
        long initialCount = trackingEventRepo.count();
        trackingEventRepo.save(expectedTrackingEvents.get(0));
        trackingEventRepo.save(expectedTrackingEvents.get(1));
        
        long count = trackingEventRepo.count();
        
        assertEquals(initialCount + 2, count);
    }

    @Test
    @Transactional
    void test_tracking_event_exists() {
        TrackingEvent savedEvent = trackingEventRepo.save(expectedTrackingEvents.get(0));
        
        boolean exists = trackingEventRepo.existsById(savedEvent.getId());
        
        assertTrue(exists);
    }
}
