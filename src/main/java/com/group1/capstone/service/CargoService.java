package com.group1.capstone.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.group1.capstone.model.exception.CargoNotFoundException;
import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.entity.User;
import com.group1.capstone.model.dto.CargoRequestDTO;
import com.group1.capstone.repository.CargoRepository;

@Service
public class CargoService {
    @Autowired
    private ProducerService producerService;

    @Autowired
    private CargoRepository cargoRepository;

    @Autowired
    private StatusService statusService;

    @Autowired
    private PortService portService;

    @Autowired
    private UserService userService;

    // 1. Find all cargos
    public List<Cargo> getAllCargos() {
        return cargoRepository.findAll();
    }

    // 2. Find cargo by ID
    public Cargo getCargoById(int id) {
        return cargoRepository.findById(id)
                .orElseThrow(() -> new CargoNotFoundException("Cargo with ID " + id + " not found."));
    }

    // 3. Get cargo count
    public long getCargoCount() {
        return cargoRepository.count();
    }

    // 4. Add cargo
    public Cargo addCargo(Cargo cargo) {
        producerService.sendMessage(cargo, "CREATED");
        return cargoRepository.save(cargo);
    }

    // 4a. Add cargo from DTO (converts foreign keys to entities)
    public Cargo addCargoFromDTO(CargoRequestDTO cargoDTO) {
        // Fetch related entities using their IDs
        Status status = statusService.getStatusById(cargoDTO.getStatusId());
        Port origin = portService.getPortById(cargoDTO.getOriginPortCode());
        Port destination = portService.getPortById(cargoDTO.getDestinationPortCode());
        User shipper = userService.getUserById(cargoDTO.getShipperId());
        User consignee = userService.getUserById(cargoDTO.getConsigneeId());

        // Create new Cargo entity
        Cargo cargo = new Cargo();
        cargo.setName(cargoDTO.getName());
        cargo.setDescriptions(cargoDTO.getDescriptions());
        cargo.setWeight(cargoDTO.getWeight());
        cargo.setStatus(status);
        cargo.setOrigin(origin);
        cargo.setDestination(destination);
        cargo.setShipper(shipper);
        cargo.setConsignee(consignee);

        // Save and return the cargo
        producerService.sendMessage(cargo, "CREATED");
        return cargoRepository.save(cargo);
    }

    // 5. Update cargo    
    public Cargo updateCargo(int id, Cargo updatedCargo) {
        producerService.sendMessage(updatedCargo, "UPDATED ");
        return cargoRepository.findById(id).map(cargo -> {
            cargo.setName(updatedCargo.getName());
            cargo.setDescriptions(updatedCargo.getDescriptions());
            cargo.setStatus(updatedCargo.getStatus());
            cargo.setDestination(updatedCargo.getDestination());
            cargo.setOrigin(updatedCargo.getOrigin());
            cargo.setWeight(updatedCargo.getWeight());

            return cargoRepository.save(cargo);
        }).orElseThrow(() -> new CargoNotFoundException("Cargo with ID " + id + " not found."));
    }

    // 5a. Update cargo from DTO (converts foreign keys to entities)
    public Cargo updateCargoFromDTO(int id, CargoRequestDTO cargoDTO) {
        return cargoRepository.findById(id).map(cargo -> {
            // Fetch related entities using their IDs
            Status status = statusService.getStatusById(cargoDTO.getStatusId());
            Port origin = portService.getPortById(cargoDTO.getOriginPortCode());
            Port destination = portService.getPortById(cargoDTO.getDestinationPortCode());
            User shipper = userService.getUserById(cargoDTO.getShipperId());
            User consignee = userService.getUserById(cargoDTO.getConsigneeId());

            // Update cargo fields
            cargo.setName(cargoDTO.getName());
            cargo.setDescriptions(cargoDTO.getDescriptions());
            cargo.setWeight(cargoDTO.getWeight());
            cargo.setStatus(status);
            cargo.setOrigin(origin);
            cargo.setDestination(destination);
            cargo.setShipper(shipper);
            cargo.setConsignee(consignee);

            // Save and return the updated cargo
            producerService.sendMessage(cargo, "UPDATED");
            return cargoRepository.save(cargo);
        }).orElseThrow(() -> new CargoNotFoundException("Cargo with ID " + id + " not found."));
    }
    
    // 6. Delete cargo
    public void deleteCargo(int id) {
        if (!cargoRepository.existsById(id)) {
            throw new CargoNotFoundException("Cargo with ID " + id + " not found.");
        }
        producerService.sendMessage(getCargoById(id), "CREATED");
        cargoRepository.deleteById(id);
    }

    // 7. Get all cargo going to selected location for the day
    public List<Cargo> getCargoGoingToPortOnDate(String portCode, LocalDate date) {
        return cargoRepository.findCargoGoingToPortOnDate(portCode, date);
    }
    
    // 8. Get all cargo coming from selected location for the day
    public List<Cargo> getCargoComingFromPortOnDate(String portCode, LocalDate date) {
        return cargoRepository.findCargoComingFromPortOnDate(portCode, date);
    }
    
    // 9. Get all cargo moving for the day, month, year
    public List<Cargo> getCargoMovingOnDate(LocalDate from, LocalDate to) {
        return cargoRepository.findCargoMovingOnDate(from, to);
    }

    // 10. Search by Cargo Name
    public List<Cargo> searchByCargoName(String name) {
        return cargoRepository.findByNameContainingIgnoreCase(name);
    }
    
    // 11. Filter by Status
    public List<Cargo> filterByStatus(int statusId) {
        return cargoRepository.findByStatusId(statusId);
    }
    

    
    // 12. Search by Cargo Name + Filter by Status
    public List<Cargo> searchByCargoNameAndStatus(String name, int statusId) {
        return cargoRepository.findByNameContainingIgnoreCaseAndStatusId(name, statusId);
    }
    
    // 13. Search by Cargo Name + Sort by Alphabetical (Ascending)
    public List<Cargo> searchByCargoNameAndSortAlphabeticalAsc(String name) {
        List<Cargo> cargos = cargoRepository.findByNameContainingIgnoreCase(name);
        cargos.sort((c1, c2) -> c1.getName().compareToIgnoreCase(c2.getName()));
        return cargos;
    }
    
    // 14. Search by Cargo Name + Sort by Alphabetical (Descending)
    public List<Cargo> searchByCargoNameAndSortAlphabeticalDesc(String name) {
        List<Cargo> cargos = cargoRepository.findByNameContainingIgnoreCase(name);
        cargos.sort((c1, c2) -> c2.getName().compareToIgnoreCase(c1.getName()));
        return cargos;
    }

    // 15. Search by Cargo Name within Created Date range
    public List<Cargo> searchByCargoNameAndDateRange(String name, LocalDate from, LocalDate to) {
        return cargoRepository.findByNameAndCreatedDateBetween(name, from, to);
    }

    // 16. Filter by Status within Created Date range
    public List<Cargo> filterByStatusAndDateRange(int statusId, LocalDate from, LocalDate to) {
        return cargoRepository.findByStatusAndCreatedDateBetween(statusId, from, to);
    }

    // 17. Search by Name + Status within Created Date range
    public List<Cargo> searchByNameStatusAndDateRange(String name, int statusId, LocalDate from, LocalDate to) {
        return cargoRepository.findByNameStatusAndCreatedDateBetween(name, statusId, from, to);
    }

    // 18. Get cargo by shipper ID
    public List<Cargo> getCargoByShipperId(int shipperId) {
        return cargoRepository.findByShipperId(shipperId);
    }

    // 19. Get cargo by consignee ID
    public List<Cargo> getCargoByConsigneeId(int consigneeId) {
        return cargoRepository.findByConsigneeId(consigneeId);
    }

    // 20. Get all cargo by user ID (either as shipper or consignee)
    public List<Cargo> getCargoByUserId(int userId) {
        return cargoRepository.findByUserId(userId);
    }
}
