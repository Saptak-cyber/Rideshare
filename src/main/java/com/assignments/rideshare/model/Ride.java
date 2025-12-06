package com.assignments.rideshare.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    
    private Date createdAt;
}
