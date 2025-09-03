package com.group1.capstone.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.dto.CargoRequestDTO;
import com.group1.capstone.service.CargoService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/cargo")
@Tag(name = "Cargo", description = "Cargo management operations")
public class CargoController {

    private final CargoService cargoService;

    public CargoController(CargoService cargoService) {
        this.cargoService = cargoService;
    }

    // 1. Get all cargos
    @GetMapping
    public ResponseEntity<List<Cargo>> getAllCargos() {
        return ResponseEntity.ok(cargoService.getAllCargos());
    }

    // 2. Get cargo by ID
    @GetMapping("/{id}")
    public ResponseEntity<Cargo> getCargoById(@PathVariable int id) {
        return ResponseEntity.ok(cargoService.getCargoById(id));
    }

    // 3. Get cargo count
    @GetMapping("/count")
    public ResponseEntity<Long> getCargoCount() {
        return ResponseEntity.ok(cargoService.getCargoCount());
    }

    // 4. Add new cargo
    @PostMapping
    public ResponseEntity<Cargo> addCargo(@RequestBody CargoRequestDTO cargoDTO) {
        return ResponseEntity.ok(cargoService.addCargoFromDTO(cargoDTO));
    }



    // 5. Update cargo from DTO (converts foreign keys to entities)
    @PutMapping("/{id}")
    public ResponseEntity<Cargo> updateCargoFromDTO(@PathVariable int id, @RequestBody CargoRequestDTO cargoDTO) {
        return ResponseEntity.ok(cargoService.updateCargoFromDTO(id, cargoDTO));
    }

    // 6. Delete cargo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCargo(@PathVariable int id) {
        cargoService.deleteCargo(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    // 7. Get all cargo going to selected location for the day
    // GET /api/cargo/destination/{portCode}/date/{date}
    // GET /api/cargo/destination/5/date/2024-01-15
    @GetMapping("/destination/{portCode}/date/{date}")
    public ResponseEntity<List<Cargo>> getCargoGoingToPortOnDate(
            @PathVariable String portCode,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(cargoService.getCargoGoingToPortOnDate(portCode, date));
    }

    // 8. Get all cargo coming from selected location for the day
    // GET /api/cargo/origin/{portCode}/date/{date}
    // GET /api/cargo/origin/3/date/2024-01-15
    @GetMapping("/origin/{portCode}/date/{date}")
    public ResponseEntity<List<Cargo>> getCargoComingFromPortOnDate(
            @PathVariable String portCode,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(cargoService.getCargoComingFromPortOnDate(portCode, date));
    }

    // 9. Get all cargo moving for the day, month, year
    // GET /api/cargo/moving/filter?from=2024-01-01&to=2025-08-29
    @GetMapping("/moving/filter")
    public ResponseEntity<List<Cargo>> getCargoMovingOnDate(
            @RequestParam(value = "from", required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(cargoService.getCargoMovingOnDate(from, to));
    }

    // 10. Search by Cargo Name
    // GET /api/cargo/search/name?q=electronics
    @GetMapping("/search/name")
    public ResponseEntity<List<Cargo>> searchByCargoName(@RequestParam("q") String name) {
        return ResponseEntity.ok(cargoService.searchByCargoName(name));
    }
    
    // 11. Filter by Status
    // GET /api/cargo/filter/status?statusId=1
    @GetMapping("/filter/status")
    public ResponseEntity<List<Cargo>> filterByStatus(@RequestParam("statusId") int statusId) {
        return ResponseEntity.ok(cargoService.filterByStatus(statusId));
    }
    

    
    // 12. Search by Cargo Name + Filter by Status (with optional date range)
    // GET /api/cargo/search/name-status?name=electronics&statusId=1
    // GET /api/cargo/search/name-status?name=electronics&statusId=1&from=2024-01-01&to=2024-12-31
    @GetMapping("/search/name-status")
    public ResponseEntity<List<Cargo>> searchByCargoNameAndStatus(
            @RequestParam("name") String name,
            @RequestParam("statusId") int statusId,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        // If both date parameters are provided, use date range search
        if (from != null && to != null) {
            return ResponseEntity.ok(cargoService.searchByNameStatusAndDateRange(name, statusId, from, to));
        }
        // Otherwise, use the original search without date filtering
        return ResponseEntity.ok(cargoService.searchByCargoNameAndStatus(name, statusId));
    }
    
    // 13. Search by Cargo Name + Sort by Alphabetical (Ascending)
    // GET /api/cargo/search/name-sort-asc?name=electronics
    @GetMapping("/search/name-sort-asc")
    public ResponseEntity<List<Cargo>> searchByCargoNameAndSortAlphabeticalAsc(@RequestParam("name") String name) {
        return ResponseEntity.ok(cargoService.searchByCargoNameAndSortAlphabeticalAsc(name));
    }
    
    // 14. Search by Cargo Name + Sort by Alphabetical (Descending)
    // GET /api/cargo/search/name-sort-desc?name=electronics
    @GetMapping("/search/name-sort-desc")
    public ResponseEntity<List<Cargo>> searchByCargoNameAndSortAlphabeticalDesc(@RequestParam("name") String name) {
        return ResponseEntity.ok(cargoService.searchByCargoNameAndSortAlphabeticalDesc(name));
    }

    // 15. Search by Cargo Name within Created Date range
    // GET /api/cargo/search/name-date?name=&from=&to=
    @GetMapping("/search/name-date")
    public ResponseEntity<List<Cargo>> searchByCargoNameAndDateRange(
            @RequestParam("name") String name,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(cargoService.searchByCargoNameAndDateRange(name, from, to));
    }

    // 16. Filter by Status within Created Date range
    // GET /api/cargo/filter/status-date?statusId=&from=&to=
    @GetMapping("/filter/status-date")
    public ResponseEntity<List<Cargo>> filterByStatusAndDateRange(
            @RequestParam("statusId") int statusId,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(cargoService.filterByStatusAndDateRange(statusId, from, to));
    }

    // 17. Get cargo by user ID with dynamic filtering
    // GET /api/cargo/user/{userId}?role=shipper
    // GET /api/cargo/user/{userId}?role=consignee
    // GET /api/cargo/user/{userId} (returns all cargo for user)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Cargo>> getCargoByUserId(
            @PathVariable int userId,
            @RequestParam(value = "role", required = false) String role) {
        
        if (role != null) {
            switch (role.toLowerCase()) {
                case "shipper":
                    return ResponseEntity.ok(cargoService.getCargoByShipperId(userId));
                case "consignee":
                    return ResponseEntity.ok(cargoService.getCargoByConsigneeId(userId));
                default:
                    // If invalid role parameter, return all cargo for user
                    return ResponseEntity.ok(cargoService.getCargoByUserId(userId));
            }
        } else {
            // No role parameter, return all cargo for user
            return ResponseEntity.ok(cargoService.getCargoByUserId(userId));
            }
        }


}
