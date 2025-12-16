package com.assignments.rideshare.controller;

import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
@PreAuthorize("hasAuthority('ROLE_DRIVER')")
@Tag(name = "Driver APIs", description = "Driver-specific endpoints - View pending rides, accept rides, view driver's rides")
public class DriverController {
    
    @Autowired
    private RideService rideService;
    
    @GetMapping("/rides/requests")
    @Operation(summary = "Get pending ride requests", 
               description = "Get all pending (REQUESTED) ride requests available for drivers to accept")
    public ResponseEntity<List<RideResponse>> getPendingRides() {
        List<RideResponse> rides = rideService.getPendingRides();
        return ResponseEntity.ok(rides);
    }
    
    @PostMapping("/rides/{rideId}/accept")
    @Operation(summary = "Accept a ride", 
               description = "Accept a pending ride request. Changes status from REQUESTED to ACCEPTED and assigns driver to the ride")
    public ResponseEntity<RideResponse> acceptRide(@PathVariable String rideId) {
        RideResponse response = rideService.acceptRide(rideId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/rides")
    @Operation(summary = "Get driver's rides", 
               description = "Get all rides that have been accepted by the current driver")
    public ResponseEntity<List<RideResponse>> getDriverRides() {
        List<RideResponse> rides = rideService.getDriverRides();
        return ResponseEntity.ok(rides);
    }
}
