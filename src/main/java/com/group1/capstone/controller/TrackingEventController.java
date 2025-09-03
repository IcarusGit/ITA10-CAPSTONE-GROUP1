package com.group1.capstone.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.group1.capstone.model.entity.TrackingEvent;
import com.group1.capstone.service.TrackingEventService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/tracking-event")
@Tag(name = "Tracking Event", description = "Tracking event operations")
public class TrackingEventController {

    private final TrackingEventService trackingEventService;

    public TrackingEventController(TrackingEventService trackingEventService) {
        this.trackingEventService = trackingEventService;
    }


    // 1. Get all tracking events
    @GetMapping
    public ResponseEntity<List<TrackingEvent>> getAllTrackingEvents() {
        return ResponseEntity.ok(trackingEventService.getAllTrackingEvents());
    }

    // 2. Get tracking event by ID
    @GetMapping("/{id}")
    public ResponseEntity<TrackingEvent> getTrackingEventById(@PathVariable int id) {
        return ResponseEntity.ok(trackingEventService.getTrackingEventById(id));
    }

    // 3. Get tracking event count
    @GetMapping("/count")
    public ResponseEntity<Long> getTrackingEventCount() {
        return ResponseEntity.ok(trackingEventService.getTrackingEventCount());
    }

    // 4. Add new tracking event
    @PostMapping
    public ResponseEntity<TrackingEvent> addTrackingEvent(@RequestBody TrackingEvent trackingEvent) {
        return ResponseEntity.ok(trackingEventService.addTrackingEvent(trackingEvent));
    }

    // 5. Update tracking event
    @PutMapping("/{id}")
    public ResponseEntity<TrackingEvent> updateTrackingEvent(@PathVariable int id, @RequestBody TrackingEvent updatedTrackingEvent) {
        return ResponseEntity.ok(trackingEventService.updateTrackingEvent(id, updatedTrackingEvent));
    }

    // 6. Delete tracking event
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrackingEvent(@PathVariable int id) {
        trackingEventService.deleteTrackingEvent(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }
    
    // 7. Get tracking events by cargo ID
    @GetMapping("/cargo/{cargoId}")
    public ResponseEntity<List<TrackingEvent>> getTrackingEventsByCargoId(@PathVariable int cargoId) {
        return ResponseEntity.ok(trackingEventService.getTrackingEventsByCargoId(cargoId));
    }
    
    // 8. Get tracking events by status ID
    @GetMapping("/status/{statusId}")
    public ResponseEntity<List<TrackingEvent>> getTrackingEventsByStatusId(@PathVariable int statusId) {
        return ResponseEntity.ok(trackingEventService.getTrackingEventsByStatusId(statusId));
    }
    
    // 9. Get tracking events by status ID and date range
    @GetMapping("/status/{statusId}/date-range")
    public ResponseEntity<List<TrackingEvent>> getTrackingEventsByStatusIdAndDateRange(
            @PathVariable int statusId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        java.time.LocalDate start = java.time.LocalDate.parse(startDate);
        java.time.LocalDate end = java.time.LocalDate.parse(endDate);
        return ResponseEntity.ok(trackingEventService.getTrackingEventsByStatusIdAndDateRange(statusId, start, end));
    }
}
 

