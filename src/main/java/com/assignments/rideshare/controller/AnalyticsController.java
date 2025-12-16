package com.assignments.rideshare.controller;

import com.assignments.rideshare.service.AnalyticsService;
import org.bson.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/rides-per-day")
    public ResponseEntity<List<Document>> ridesPerDay() {
        return ResponseEntity.ok(analyticsService.ridesPerDay());
    }

    @GetMapping("/driver/{driverId}/summary")
    public ResponseEntity<Document> driverSummary(@PathVariable String driverId) {
        return ResponseEntity.ok(analyticsService.driverSummary(driverId));
    }

    @GetMapping("/user/{userId}/spending")
    public ResponseEntity<Document> userSpending(@PathVariable String userId) {
        return ResponseEntity.ok(analyticsService.userSpending(userId));
    }

    @GetMapping("/status-summary")
    public ResponseEntity<List<Document>> statusSummary() {
        return ResponseEntity.ok(analyticsService.statusSummary());
    }
}

