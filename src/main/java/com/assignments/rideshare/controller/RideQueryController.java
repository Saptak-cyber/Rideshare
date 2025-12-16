package com.assignments.rideshare.controller;

import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.service.RideQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Ride Query APIs", description = "Advanced ride querying endpoints - Search, filter, sort, and paginate rides")
public class RideQueryController {

    private final RideQueryService rideQueryService;

    public RideQueryController(RideQueryService rideQueryService) {
        this.rideQueryService = rideQueryService;
    }

    @GetMapping("/rides/search")
    @Operation(summary = "Search rides by location", 
               description = "Search rides by pickup or drop location using case-insensitive regex matching (OR query)")
    public ResponseEntity<List<RideResponse>> search(@RequestParam String text) {
        return ResponseEntity.ok(rideQueryService.searchByLocation(text));
    }

    @GetMapping("/rides/filter-distance")
    @Operation(summary = "Filter rides by distance range", 
               description = "Filter rides by distance range using min and max values (gte/lte operators)")
    public ResponseEntity<List<RideResponse>> filterDistance(@RequestParam(required = false) Double min,
                                                             @RequestParam(required = false) Double max) {
        return ResponseEntity.ok(rideQueryService.filterByDistance(min, max));
    }

    @GetMapping("/rides/filter-date-range")
    @Operation(summary = "Filter rides by date range", 
               description = "Filter rides between two dates using AND criteria (start <= rideDate <= end)")
    public ResponseEntity<List<RideResponse>> filterDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(rideQueryService.filterByDateRange(start, end));
    }

    @GetMapping("/rides/sort")
    @Operation(summary = "Sort rides by fare", 
               description = "Sort rides by fare amount in ascending or descending order")
    public ResponseEntity<List<RideResponse>> sortByFare(@RequestParam(defaultValue = "asc") String order) {
        return ResponseEntity.ok(rideQueryService.sortByFare(order));
    }

    @GetMapping("/rides/user/{userId}")
    @Operation(summary = "Get rides for user", 
               description = "Get all rides for a specific user using basic equality filter")
    public ResponseEntity<List<RideResponse>> ridesForUser(@PathVariable String userId) {
        return ResponseEntity.ok(rideQueryService.ridesForUser(userId));
    }

    @GetMapping("/rides/user/{userId}/status/{status}")
    @Operation(summary = "Get rides for user by status", 
               description = "Get rides for a user filtered by status using AND query combining two equalities")
    public ResponseEntity<List<RideResponse>> ridesForUserByStatus(@PathVariable String userId,
                                                                   @PathVariable String status) {
        return ResponseEntity.ok(rideQueryService.ridesForUserByStatus(userId, status));
    }

    @GetMapping("/driver/{driverId}/active-rides")
    @Operation(summary = "Get driver's active rides", 
               description = "Get all active (ACCEPTED) rides for a specific driver")
    public ResponseEntity<List<RideResponse>> activeRides(@PathVariable String driverId) {
        return ResponseEntity.ok(rideQueryService.driverActiveRides(driverId));
    }

    @GetMapping("/rides/filter-status")
    @Operation(summary = "Filter rides by status and keyword", 
               description = "Filter rides by status AND (pickup OR drop location contains keyword) - Hybrid AND+OR query")
    public ResponseEntity<List<RideResponse>> filterStatus(@RequestParam(required = false) String status,
                                                           @RequestParam(required = false) String search) {
        return ResponseEntity.ok(rideQueryService.filterStatusWithSearch(status, search));
    }

    @GetMapping("/rides/advanced-search")
    @Operation(summary = "Advanced search with pagination", 
               description = "Multi-field search with status filter, sorting, and pagination - Real-world Mongo searching pattern")
    public ResponseEntity<List<RideResponse>> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(rideQueryService.advancedSearch(search, status, sort, order, page, size));
    }

    @GetMapping("/rides/date/{date}")
    @Operation(summary = "Get rides on specific date", 
               description = "Get all rides on a specific date using LocalDate equality matching")
    public ResponseEntity<List<RideResponse>> ridesOnDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(rideQueryService.ridesOnDate(date));
    }
}

