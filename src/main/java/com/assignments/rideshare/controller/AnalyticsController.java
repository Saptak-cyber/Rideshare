package com.assignments.rideshare.controller;

import com.assignments.rideshare.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.bson.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics APIs", description = "MongoDB aggregation-based analytics endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/rides-per-day")
    @Operation(summary = "Get rides per day", 
               description = "Get count of rides grouped by date using MongoDB aggregation (GROUP + COUNT + SORT)")
    public ResponseEntity<List<Document>> ridesPerDay() {
        return ResponseEntity.ok(analyticsService.ridesPerDay());
    }

    @GetMapping("/driver/{driverId}/summary")
    @Operation(summary = "Get driver summary", 
               description = "Get driver statistics: total rides, completed rides, cancelled rides, average distance, and total fare. Uses MATCH → GROUP → PROJECT aggregation pipeline")
    public ResponseEntity<Document> driverSummary(@PathVariable String driverId) {
        return ResponseEntity.ok(analyticsService.driverSummary(driverId));
    }

    @GetMapping("/user/{userId}/spending")
    @Operation(summary = "Get user spending analytics", 
               description = "Get total spending and completed rides count for a user. Uses MATCH (userId + status) → GROUP → SUM aggregation")
    public ResponseEntity<Document> userSpending(@PathVariable String userId) {
        return ResponseEntity.ok(analyticsService.userSpending(userId));
    }

    @GetMapping("/status-summary")
    @Operation(summary = "Get status summary", 
               description = "Get count of rides grouped by status using MongoDB aggregation (GROUP + COUNT)")
    public ResponseEntity<List<Document>> statusSummary() {
        return ResponseEntity.ok(analyticsService.statusSummary());
    }
}

