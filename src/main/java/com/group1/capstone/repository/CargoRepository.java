package com.group1.capstone.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group1.capstone.model.entity.Cargo;



@Repository
public interface CargoRepository extends JpaRepository<Cargo, Integer> {
    // All cargo going to selected location for the day
    @Query(value = "SELECT * FROM cargo WHERE destination = :portCode AND DATE(created_at) = :date", nativeQuery = true)
    List<Cargo> findCargoGoingToPortOnDate(@Param("portCode") String portCode, @Param("date") LocalDate date);

    // All cargo coming from selected location for the day
    @Query(value = "SELECT * FROM cargo WHERE origin = :portCode AND DATE(created_at) = :date", nativeQuery = true)
    List<Cargo> findCargoComingFromPortOnDate(@Param("portCode") String portCode, @Param("date") LocalDate date);
        
    // All cargo moving for the day, month, year
    @Query(value = "SELECT * FROM cargo WHERE DATE(created_at) BETWEEN :from AND :to", nativeQuery = true)
    List<Cargo> findCargoMovingOnDate(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // Search by Cargo Name (case-insensitive)
    List<Cargo> findByNameContainingIgnoreCase(String name);

    // Filter by Status
    List<Cargo> findByStatusId(int statusId);
    
    // Search by Cargo Name and Filter by Status
    List<Cargo> findByNameContainingIgnoreCaseAndStatusId(String name, int statusId);

    // Search by Cargo Name within Created Date range
    @Query(value = "SELECT * FROM cargo WHERE LOWER(name) LIKE LOWER(CONCAT('%', :name, '%')) AND DATE(created_at) BETWEEN :from AND :to", nativeQuery = true)
    List<Cargo> findByNameAndCreatedDateBetween(@Param("name") String name, @Param("from") LocalDate from, @Param("to") LocalDate to);

    // Filter by Status within Created Date range
    @Query(value = "SELECT * FROM cargo WHERE status_id = :statusId AND DATE(created_at) BETWEEN :from AND :to", nativeQuery = true)
    List<Cargo> findByStatusAndCreatedDateBetween(@Param("statusId") int statusId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    // Search by Name + Status within Created Date range
    @Query(value = "SELECT * FROM cargo WHERE LOWER(name) LIKE LOWER(CONCAT('%', :name, '%')) AND status_id = :statusId AND DATE(created_at) BETWEEN :from AND :to", nativeQuery = true)
    List<Cargo> findByNameStatusAndCreatedDateBetween(@Param("name") String name, @Param("statusId") int statusId, @Param("from") LocalDate from, @Param("to") LocalDate to);
    
    // Find cargo by shipper ID
    List<Cargo> findByShipperId(int shipperId);
    
    // Find cargo by consignee ID
    List<Cargo> findByConsigneeId(int consigneeId);
    
    // Find all cargo by user ID (either as shipper or consignee)
    @Query(value = "SELECT * FROM cargo WHERE shipper = :userId OR consignee = :userId", nativeQuery = true)
    List<Cargo> findByUserId(@Param("userId") int userId);
    
    // Find all with custom sorting
    List<Cargo> findAll(Sort sort);
}