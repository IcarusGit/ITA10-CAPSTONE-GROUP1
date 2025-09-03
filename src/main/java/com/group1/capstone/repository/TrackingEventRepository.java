package com.group1.capstone.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group1.capstone.model.entity.TrackingEvent;

@Repository
public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Integer> {
    
    // 1. Get tracking events by cargo ID
    List<TrackingEvent> findByCargoId(int cargoId);
    
    // 2. Get tracking events by status ID
    List<TrackingEvent> findByStatusId(int statusId);
    
    // 3. Get tracking events by status ID and date range
    @Query(value = "SELECT * FROM tracking_event WHERE status_id = :statusId AND DATE(created_at) BETWEEN :startDate AND :endDate", nativeQuery = true)
    List<TrackingEvent> findByStatusIdAndDateRange(@Param("statusId") int statusId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
 
}
