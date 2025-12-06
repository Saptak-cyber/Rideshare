package com.assignments.rideshare.controller;

import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@PreAuthorize("hasAuthority('ROLE_USER')")
public class UserController {
    
    @Autowired
    private RideService rideService;
    
    @GetMapping("/rides")
    public ResponseEntity<List<RideResponse>> getUserRides() {
        List<RideResponse> rides = rideService.getUserRides();
        return ResponseEntity.ok(rides);
    }
}
