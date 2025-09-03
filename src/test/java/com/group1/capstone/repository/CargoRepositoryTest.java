package com.group1.capstone.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.entity.User;
import com.group1.capstone.repository.StatusRepository;
import com.group1.capstone.repository.PortRepository;
import com.group1.capstone.repository.UserRepository;

import jakarta.transaction.Transactional;

@SpringBootTest
public class CargoRepositoryTest {
    
    @Autowired
    CargoRepository cargoRepo;
    
    @Autowired
    StatusRepository statusRepo;
    
    @Autowired
    PortRepository portRepo;
    
    @Autowired
    UserRepository userRepo;

    private List<Cargo> expectedCargos;
    private Status testStatus;
    private Port testOriginPort;
    private Port testDestPort;
    private User testShipper;
    private User testConsignee;

    @BeforeEach
    void setup() {
        // Create test data for related entities
        createTestEntities();
        
        expectedCargos = new ArrayList<Cargo>();
        
        // Create test cargos
        Cargo cargo1 = new Cargo();
        cargo1.setName("Test Cargo 1");
        cargo1.setDescriptions("Test Cargo Description 1");
        cargo1.setWeight(100.0f);
        cargo1.setOrigin(testOriginPort);
        cargo1.setDestination(testDestPort);
        cargo1.setShipper(testShipper);
        cargo1.setConsignee(testConsignee);
        cargo1.setStatus(testStatus);
        
        Cargo cargo2 = new Cargo();
        cargo2.setName("Test Cargo 2");
        cargo2.setDescriptions("Test Cargo Description 2");
        cargo2.setWeight(200.0f);
        cargo2.setOrigin(testOriginPort);
        cargo2.setDestination(testDestPort);
        cargo2.setShipper(testShipper);
        cargo2.setConsignee(testConsignee);
        cargo2.setStatus(testStatus);
        
        expectedCargos.add(cargo1);
        expectedCargos.add(cargo2);
    }
    
    private void createTestEntities() {
        // Create test status
        testStatus = new Status();
        testStatus.setStatusCode("TEST");
        testStatus.setStatusType("Test Status Type");
        testStatus = statusRepo.save(testStatus);
        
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
        testShipper.setFirstName("Test");
        testShipper.setLastName("Shipper");
        testShipper.setUsername("testshipper_cargo");
        testShipper.setEmail("shipper.cargo@test.com");
        testShipper.setRole("USER");
        testShipper.setPassword("password");
        testShipper.setContactNumber("1111111111");
        testShipper = userRepo.save(testShipper);
        
        testConsignee = new User();
        testConsignee.setFirstName("Test");
        testConsignee.setLastName("Consignee");
        testConsignee.setUsername("testconsignee_cargo");
        testConsignee.setEmail("consignee.cargo@test.com");
        testConsignee.setRole("USER");
        testConsignee.setPassword("password");
        testConsignee.setContactNumber("2222222222");
        testConsignee = userRepo.save(testConsignee);
    }

    @Test
    @Transactional
    void test_add_valid_Cargo() {
        long initialCount = cargoRepo.count();
        Cargo createdCargo = cargoRepo.save(expectedCargos.get(0));

        assertEquals(initialCount + 1, cargoRepo.count());
        assertEquals(expectedCargos.get(0).getName(), createdCargo.getName());
        assertEquals(expectedCargos.get(0).getDescriptions(), createdCargo.getDescriptions());
        assertEquals(expectedCargos.get(0).getWeight(), createdCargo.getWeight(), 0.01f);
        assertEquals(expectedCargos.get(0).getStatus().getId(), createdCargo.getStatus().getId());
        assertEquals(expectedCargos.get(0).getOrigin().getPortCode(), createdCargo.getOrigin().getPortCode());
        assertEquals(expectedCargos.get(0).getDestination().getPortCode(), createdCargo.getDestination().getPortCode());
        assertEquals(expectedCargos.get(0).getShipper().getId(), createdCargo.getShipper().getId());
        assertEquals(expectedCargos.get(0).getConsignee().getId(), createdCargo.getConsignee().getId());
    }

    @Test
    @Transactional
    void test_find_by_cargo_id() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        
        Optional<Cargo> foundCargo = cargoRepo.findById(savedCargo.getId());
        
        assertTrue(foundCargo.isPresent());
        assertEquals(expectedCargos.get(0).getName(), foundCargo.get().getName());
        assertEquals(expectedCargos.get(0).getWeight(), foundCargo.get().getWeight(), 0.01f);
    }

    @Test
    @Transactional
    void test_find_all_cargos() {
        long initialCount = cargoRepo.count();
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> allCargos = cargoRepo.findAll();
        
        assertEquals(initialCount + 2, allCargos.size());
    }

    @Test
    @Transactional
    void test_find_by_name_containing() {
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> cargosByName = cargoRepo.findByNameContainingIgnoreCase("Test Cargo");
        
        assertEquals(2, cargosByName.size());
        assertTrue(cargosByName.stream().allMatch(cargo -> cargo.getName().contains("Test Cargo")));
    }

    @Test
    @Transactional
    void test_find_by_status_id() {
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> cargosByStatus = cargoRepo.findByStatusId(testStatus.getId());
        
        assertEquals(2, cargosByStatus.size());
        assertTrue(cargosByStatus.stream().allMatch(cargo -> cargo.getStatus().getId() == testStatus.getId()));
    }

    @Test
    @Transactional
    void test_find_by_shipper_id() {
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> cargosByShipper = cargoRepo.findByShipperId(testShipper.getId());
        
        assertEquals(2, cargosByShipper.size());
        assertTrue(cargosByShipper.stream().allMatch(cargo -> cargo.getShipper().getId() == testShipper.getId()));
    }

    @Test
    @Transactional
    void test_find_by_consignee_id() {
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> cargosByConsignee = cargoRepo.findByConsigneeId(testConsignee.getId());
        
        assertEquals(2, cargosByConsignee.size());
        assertTrue(cargosByConsignee.stream().allMatch(cargo -> cargo.getConsignee().getId() == testConsignee.getId()));
    }

    @Test
    @Transactional
    void test_find_by_user_id() {
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        List<Cargo> cargosByUser = cargoRepo.findByUserId(testShipper.getId());
        
        assertEquals(2, cargosByUser.size());
        assertTrue(cargosByUser.stream().allMatch(cargo -> 
            cargo.getShipper().getId() == testShipper.getId() || 
            cargo.getConsignee().getId() == testShipper.getId()));
    }

    @Test
    @Transactional
    void test_find_cargo_going_to_port_on_date() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        LocalDate today = LocalDate.now();
        
        List<Cargo> cargosGoingToPort = cargoRepo.findCargoGoingToPortOnDate(testDestPort.getPortCode(), today);
        
        assertTrue(cargosGoingToPort.size() >= 1);
        assertTrue(cargosGoingToPort.stream().anyMatch(cargo -> cargo.getId() == savedCargo.getId()));
    }

    @Test
    @Transactional
    void test_find_cargo_coming_from_port_on_date() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        LocalDate today = LocalDate.now();
        
        List<Cargo> cargosComingFromPort = cargoRepo.findCargoComingFromPortOnDate(testOriginPort.getPortCode(), today);
        
        assertTrue(cargosComingFromPort.size() >= 1);
        assertTrue(cargosComingFromPort.stream().anyMatch(cargo -> cargo.getId() == savedCargo.getId()));
    }

    @Test
    @Transactional
    void test_find_cargo_moving_on_date() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        
        List<Cargo> cargosMoving = cargoRepo.findCargoMovingOnDate(today, tomorrow);
        
        assertTrue(cargosMoving.size() >= 1);
        assertTrue(cargosMoving.stream().anyMatch(cargo -> cargo.getId() == savedCargo.getId()));
    }

    @Test
    @Transactional
    void test_update_cargo() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        
        // Update the cargo
        savedCargo.setName("Updated Cargo Name");
        savedCargo.setWeight(150.0f);
        Cargo updatedCargo = cargoRepo.save(savedCargo);
        
        assertEquals("Updated Cargo Name", updatedCargo.getName());
        assertEquals(150.0f, updatedCargo.getWeight(), 0.01f);
        assertEquals(savedCargo.getId(), updatedCargo.getId());
    }

    @Test
    @Transactional
    void test_delete_cargo() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        long initialCount = cargoRepo.count();
        
        cargoRepo.deleteById(savedCargo.getId());
        
        assertEquals(initialCount - 1, cargoRepo.count());
        assertTrue(cargoRepo.findById(savedCargo.getId()).isEmpty());
    }

    @Test
    @Transactional
    void test_cargo_count() {
        long initialCount = cargoRepo.count();
        cargoRepo.save(expectedCargos.get(0));
        cargoRepo.save(expectedCargos.get(1));
        
        long count = cargoRepo.count();
        
        assertEquals(initialCount + 2, count);
    }

    @Test
    @Transactional
    void test_cargo_exists() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        
        boolean exists = cargoRepo.existsById(savedCargo.getId());
        
        assertTrue(exists);
    }

    @Test
    @Transactional
    void test_cargo_creation_timestamps() {
        Cargo createdCargo = cargoRepo.save(expectedCargos.get(0));
        
        assertTrue(createdCargo.getCreatedAt() != null);
        assertTrue(createdCargo.getUpdatedAt() != null);
        assertEquals(createdCargo.getCreatedAt(), createdCargo.getUpdatedAt());
    }

    @Test
    @Transactional
    void test_cargo_update_timestamps() {
        Cargo savedCargo = cargoRepo.save(expectedCargos.get(0));
        Timestamp originalCreatedAt = savedCargo.getCreatedAt();
        
        // Update the cargo
        savedCargo.setName("Updated Name");
        Cargo updatedCargo = cargoRepo.save(savedCargo);
        
        // Verify createdAt remains the same
        assertEquals(originalCreatedAt, updatedCargo.getCreatedAt());
        
        // Verify updatedAt is not null (basic validation)
        assertTrue(updatedCargo.getUpdatedAt() != null, "Updated timestamp should not be null");
        
        // Verify the update actually happened
        assertEquals("Updated Name", updatedCargo.getName());
    }
}
