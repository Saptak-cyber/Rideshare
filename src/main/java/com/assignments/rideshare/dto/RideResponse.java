package com.assignments.rideshare.dto;

import com.assignments.rideshare.model.Ride;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideResponse {
    
    private String id;
    private String userId;
    private String driverId;
    private String pickupLocation;
    private String dropLocation;
    private String status;
    private Date createdAt;
    private Double distanceKm;
    private Double fareAmount;
    private LocalDate rideDate;
    
    public static RideResponse fromRide(Ride ride) {
        return new RideResponse(
            ride.getId(),
            ride.getUserId(),
            ride.getDriverId(),
            ride.getPickupLocation(),
            ride.getDropLocation(),
            ride.getStatus(),
            ride.getCreatedAt(),
            ride.getDistanceKm(),
            ride.getFareAmount(),
            ride.getRideDate()
        );
    }
}
