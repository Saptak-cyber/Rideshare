package com.assignments.rideshare.controller;

import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.service.RideQueryService;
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
public class RideQueryController {

    private final RideQueryService rideQueryService;

    public RideQueryController(RideQueryService rideQueryService) {
        this.rideQueryService = rideQueryService;
    }

    @GetMapping("/rides/search")
    public ResponseEntity<List<RideResponse>> search(@RequestParam String text) {
        return ResponseEntity.ok(rideQueryService.searchByLocation(text));
    }

    @GetMapping("/rides/filter-distance")
    public ResponseEntity<List<RideResponse>> filterDistance(@RequestParam(required = false) Double min,
                                                             @RequestParam(required = false) Double max) {
        return ResponseEntity.ok(rideQueryService.filterByDistance(min, max));
    }

    @GetMapping("/rides/filter-date-range")
    public ResponseEntity<List<RideResponse>> filterDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(rideQueryService.filterByDateRange(start, end));
    }

    @GetMapping("/rides/sort")
    public ResponseEntity<List<RideResponse>> sortByFare(@RequestParam(defaultValue = "asc") String order) {
        return ResponseEntity.ok(rideQueryService.sortByFare(order));
    }

    @GetMapping("/rides/user/{userId}")
    public ResponseEntity<List<RideResponse>> ridesForUser(@PathVariable String userId) {
        return ResponseEntity.ok(rideQueryService.ridesForUser(userId));
    }

    @GetMapping("/rides/user/{userId}/status/{status}")
    public ResponseEntity<List<RideResponse>> ridesForUserByStatus(@PathVariable String userId,
                                                                   @PathVariable String status) {
        return ResponseEntity.ok(rideQueryService.ridesForUserByStatus(userId, status));
    }

    @GetMapping("/driver/{driverId}/active-rides")
    public ResponseEntity<List<RideResponse>> activeRides(@PathVariable String driverId) {
        return ResponseEntity.ok(rideQueryService.driverActiveRides(driverId));
    }

    @GetMapping("/rides/filter-status")
    public ResponseEntity<List<RideResponse>> filterStatus(@RequestParam(required = false) String status,
                                                           @RequestParam(required = false) String search) {
        return ResponseEntity.ok(rideQueryService.filterStatusWithSearch(status, search));
    }

    @GetMapping("/rides/advanced-search")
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
    public ResponseEntity<List<RideResponse>> ridesOnDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(rideQueryService.ridesOnDate(date));
    }
}

