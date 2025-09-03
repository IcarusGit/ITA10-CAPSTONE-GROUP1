package com.group1.capstone.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.repository.CargoRepository;

@SpringBootTest
public class CargoServiceTest {
    @InjectMocks
    private CargoService cargoService;

    @Mock
    private CargoRepository cargoRepository;

    @Autowired
    private ServiceDummyData serviceDummyData;

    @Test
    @DisplayName("Get all cargo")
    void test_given_cargo_when_getAllcargos_then_should_return_cargo_list() {
        when(cargoRepository.findAll()).thenReturn(serviceDummyData.dummyCargoList());
        assertEquals(serviceDummyData.dummyCargoList(), cargoService.getAllCargos());
    }

    @Test
    @DisplayName("Get cargo by ID")
    void test_given_cargo_id_when_getCargoByID_then_should_return_cargo_object() {

        when(cargoRepository.findById(anyInt())).thenReturn(Optional.of(serviceDummyData.dummyCargoList().get(0)));

        Cargo result = cargoService.getCargoById(1);

        assertEquals(result.getId(), serviceDummyData.dummyCargoList().get(0).getId());
        assertEquals(result.getName(), serviceDummyData.dummyCargoList().get(0).getName());
        assertEquals(result.getDescriptions(), serviceDummyData.dummyCargoList().get(0).getDescriptions());
        assertEquals(result.getWeight(), serviceDummyData.dummyCargoList().get(0).getWeight());
        assertEquals(result.getStatus(), serviceDummyData.dummyCargoList().get(0).getStatus());
        assertEquals(result.getOrigin(), serviceDummyData.dummyCargoList().get(0).getOrigin());
        assertEquals(result.getDestination(), serviceDummyData.dummyCargoList().get(0).getDestination());
        assertEquals(result.getShipper(), serviceDummyData.dummyCargoList().get(0).getShipper());
        assertEquals(result.getConsignee(), serviceDummyData.dummyCargoList().get(0).getConsignee());
    }

    @Test
    @DisplayName("Add cargo")
    void test_cargo_object_when_addcargo_then_should_return_cargo() {
        // when(cargoRepository.save(any())).thenReturn(serviceDummyData.dummyCargoList().get(1));

        // Cargo cargo = new Cargo();
        // cargo.setId(1);
        // cargo.("Sebas");
        // cargo.setLastName("Tian");
        // cargo.setcargoname("SebasTian");
        // cargo.setEmail("seabstian@gmail.com");
        // cargo.setRole("cargo");
        // cargo.setContactNumber("096000000001");
        // cargo.setPassword("xxxxxxxxx");

        // assertEquals(cargo.getFirstName(), serviceDummyData.dummycargoList().get(1).getFirstName());
        // assertEquals(cargo.getLastName(), serviceDummyData.dummycargoList().get(1).getLastName());
        // assertEquals(cargo.getcargoname(), serviceDummyData.dummycargoList().get(1).getcargoname());
        // assertEquals(cargo.getEmail(), serviceDummyData.dummycargoList().get(1).getEmail());
        // assertEquals(cargo.getPassword(), serviceDummyData.dummycargoList().get(1).getPassword());
        // assertEquals(cargo.getRole(), serviceDummyData.dummycargoList().get(1).getRole());
        // assertEquals(cargo.getContactNumber(), serviceDummyData.dummycargoList().get(1).getContactNumber());
    }
}
