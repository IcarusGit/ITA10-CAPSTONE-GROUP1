package com.group1.capstone.service;

import com.group1.capstone.model.exception.TrackingEventNotFoundException;
import com.group1.capstone.model.entity.TrackingEvent;
import com.group1.capstone.repository.TrackingEventRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrackingEventService {
    @Autowired
    private ProducerService producerService;

    @Autowired
    private TrackingEventRepository trackingEventRepository;


    @Autowired
    private CargoService cargoService;

    @Autowired
    private StatusService statusService;


    // 1. Find all TrackingEvent
    public List<TrackingEvent> getAllTrackingEvents() {
        return trackingEventRepository.findAll();
    }

    // 2. Find TrackingEvent by ID
    public TrackingEvent getTrackingEventById(int id) {
        return trackingEventRepository.findById(id)
                .orElseThrow(() -> new TrackingEventNotFoundException("Tracking Event with ID " + id + " not found."));
    }

    // 3. Get TrackingEvent count
    public long getTrackingEventCount() {
        return trackingEventRepository.count();
    }

    // 4. Add TrackingEvent
    public TrackingEvent addTrackingEvent(TrackingEvent te) {
        List<String> convertedTEList = convertTrackingEventValues(te.getStatus().getId(), te.getCargo().getId());
        producerService.sendMessage(te, convertedTEList.get(0), convertedTEList.get(1), "CREATED");
        return trackingEventRepository.save(te);
    }

    // 5. Update TrackingEvent    
    public TrackingEvent updateTrackingEvent(int id, TrackingEvent updatedTrackingEvent) {
        return trackingEventRepository.findById(id).map(trackingEvent -> {
            trackingEvent.setCargo(updatedTrackingEvent.getCargo());
            trackingEvent.setStatus(updatedTrackingEvent.getStatus());

            return trackingEventRepository.save(trackingEvent);
        }).orElseThrow(() -> new TrackingEventNotFoundException("Tracking Event with ID " + id + " not found."));
    }
    
    // 6. Delete TrackingEvent
    public void deleteTrackingEvent(int id) {
        if (!trackingEventRepository.existsById(id)) {
            throw new TrackingEventNotFoundException("Tracking Event with ID " + id + " not found.");
        }
        trackingEventRepository.deleteById(id);
    }

    // 7. Get tracking events by cargo ID
    public List<TrackingEvent> getTrackingEventsByCargoId(int cargoId) {
        return trackingEventRepository.findByCargoId(cargoId);
    }

    // 8. Get tracking events by status ID
    public List<TrackingEvent> getTrackingEventsByStatusId(int statusId) {
        return trackingEventRepository.findByStatusId(statusId);
    }

    // 9. Get tracking events by status ID and date range
    public List<TrackingEvent> getTrackingEventsByStatusIdAndDateRange(int statusId, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return trackingEventRepository.findByStatusIdAndDateRange(statusId, startDate, endDate);
    }

    public List<String> convertTrackingEventValues(int status, int cargo){
        return List.of(
            statusService.getStatusById(status).getStatusType(),
            cargoService.getCargoById(cargo).getName()
        );
    }
}
