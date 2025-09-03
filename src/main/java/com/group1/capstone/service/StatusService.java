package com.group1.capstone.service;

import java.util.List;

import com.group1.capstone.model.entity.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.group1.capstone.model.exception.StatusNotFoundException;
import com.group1.capstone.repository.StatusRepository;

@Service
public class StatusService {
    @Autowired
    private StatusRepository statusRepository;

    // 1. Find all status
    public List<Status> getAllStatus() {
        return statusRepository.findAll();
    }

    // 2. Find status by ID
    public Status getStatusById(int id) {
        return statusRepository.findById(id)
                .orElseThrow(() -> new StatusNotFoundException("Status with ID " + id + " not found."));
    }

    // 3. Get status count
    public long getStatusCount() {
        return statusRepository.count();
    }

    // 4. Add status
    public Status addStatus(Status status) {
        return statusRepository.save(status);
    }

    // 5. Update status    
    public Status updateStatus(int id, Status updatedStatus) {
        return statusRepository.findById(id).map(status -> {
            // Only update fields that are not null in the updatedStatus
            if (updatedStatus.getStatusCode() != null) {
                status.setStatusCode(updatedStatus.getStatusCode());
            }
            if (updatedStatus.getStatusType() != null) {
                status.setStatusType(updatedStatus.getStatusType());
            }

            return statusRepository.save(status);
        }).orElseThrow(() -> new StatusNotFoundException("Status with ID " + id + " not found."));
    }
    
    // 6. Delete status
    public void deleteStatus(int id) {
        if (!statusRepository.existsById(id)) {
            throw new StatusNotFoundException("Status with ID " + id + " not found.");
        }
        statusRepository.deleteById(id);
    }


}