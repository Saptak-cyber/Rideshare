package com.assignments.rideshare.controller;

import com.assignments.rideshare.dto.CreateRideRequest;
import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rides")
@Tag(name = "Core Ride APIs", description = "Core ride management endpoints - Create and complete rides")
public class RideController {
    
    @Autowired
    private RideService rideService;
    
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    @Operation(summary = "Create a new ride", 
               description = "Create a new ride request. Requires ROLE_USER. Returns the created ride with ID, status, and details.")
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody CreateRideRequest request) {
        RideResponse response = rideService.createRide(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{rideId}/complete")
    @Operation(summary = "Complete a ride", 
               description = "Mark a ride as completed. Can be called by either the passenger or driver.")
    public ResponseEntity<RideResponse> completeRide(@PathVariable String rideId) {
        RideResponse response = rideService.completeRide(rideId);
        return ResponseEntity.ok(response);
    }
}
