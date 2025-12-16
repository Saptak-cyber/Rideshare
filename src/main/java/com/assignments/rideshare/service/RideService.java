package com.assignments.rideshare.service;

import com.assignments.rideshare.dto.CreateRideRequest;
import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.exception.BadRequestException;
import com.assignments.rideshare.exception.NotFoundException;
import com.assignments.rideshare.exception.UnauthorizedException;
import com.assignments.rideshare.model.Ride;
import com.assignments.rideshare.model.User;
import com.assignments.rideshare.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {
    
    @Autowired
    private RideRepository rideRepository;
    
    @Autowired
    private UserService userService;
    
    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    
    private String getCurrentUserId() {
        String username = getCurrentUsername();
        User user = userService.findByUsername(username);
        return user.getId();
    }
    
    public RideResponse createRide(CreateRideRequest request) {
        String userId = getCurrentUserId();
        
        Ride ride = new Ride();
        ride.setUserId(userId);
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        // Default to 0.0 if not provided (as documented in API)
        ride.setDistanceKm(request.getDistanceKm() != null ? request.getDistanceKm() : 0.0);
        ride.setFareAmount(request.getFareAmount() != null ? request.getFareAmount() : 0.0);
        ride.setCreatedAt(new Date());
        ride.setRideDate(LocalDate.now());
        
        Ride savedRide = rideRepository.save(ride);
        return RideResponse.fromRide(savedRide);
    }
    
    public List<RideResponse> getPendingRides() {
        List<Ride> rides = rideRepository.findByStatus("REQUESTED");
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }
    
    public RideResponse acceptRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        
        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in REQUESTED status");
        }
        
        String driverId = getCurrentUserId();
        ride.setDriverId(driverId);
        ride.setStatus("ACCEPTED");
        
        Ride updatedRide = rideRepository.save(ride);
        return RideResponse.fromRide(updatedRide);
    }
    
    public RideResponse completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        
        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be in ACCEPTED status to complete");
        }
        
        // Verify user is either passenger or driver
        String currentUserId = getCurrentUserId();
        if (!currentUserId.equals(ride.getUserId()) && !currentUserId.equals(ride.getDriverId())) {
            throw new UnauthorizedException("You are not authorized to complete this ride");
        }
        
        ride.setStatus("COMPLETED");
        Ride updatedRide = rideRepository.save(ride);
        return RideResponse.fromRide(updatedRide);
    }
    
    public List<RideResponse> getUserRides() {
        String userId = getCurrentUserId();
        List<Ride> rides = rideRepository.findByUserId(userId);
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }
    
    public List<RideResponse> getDriverRides() {
        String driverId = getCurrentUserId();
        List<Ride> rides = rideRepository.findByDriverId(driverId);
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }
}
