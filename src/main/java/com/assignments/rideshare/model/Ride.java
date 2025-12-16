package com.assignments.rideshare.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rides")
public class Ride {
    
    @Id
    private String id;
    
    private String userId; // Passenger ID
    
    private String driverId; // Driver ID (nullable initially)
    
    private String pickupLocation;
    
    private String dropLocation;
    
    private String status; // REQUESTED, ACCEPTED, COMPLETED
    
    // Optional metrics for analytics/search
    private Double distanceKm;
    
    private Double fareAmount;
    
    private Date createdAt;
    
    // Stored without time component to simplify date-based filters
    private LocalDate rideDate;
}
