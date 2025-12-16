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
@RequestMapping("/api/v1/user")
@PreAuthorize("hasAuthority('ROLE_USER')")
@Tag(name = "User APIs", description = "User-specific endpoints - View user's own rides")
public class UserController {
    
    @Autowired
    private RideService rideService;
    
    @GetMapping("/rides")
    @Operation(summary = "Get user's rides", 
               description = "Get all rides created by the current user")
    public ResponseEntity<List<RideResponse>> getUserRides() {
        List<RideResponse> rides = rideService.getUserRides();
        return ResponseEntity.ok(rides);
    }
}
