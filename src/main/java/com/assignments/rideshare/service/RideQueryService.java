package com.assignments.rideshare.service;

import com.assignments.rideshare.dto.RideResponse;
import com.assignments.rideshare.model.Ride;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RideQueryService {

    private final MongoTemplate mongoTemplate;

    public RideQueryService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<RideResponse> searchByLocation(String text) {
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        );
        return mapRides(find(criteria));
    }

    public List<RideResponse> filterByDistance(Double min, Double max) {
        Criteria criteria = Criteria.where("distanceKm");
        if (min != null) {
            criteria = criteria.gte(min);
        }
        if (max != null) {
            criteria = criteria.lte(max);
        }
        if (min == null && max == null) {
            return mapRides(find(null));
        }
        return mapRides(find(criteria));
    }

    public List<RideResponse> filterByDateRange(LocalDate start, LocalDate end) {
        Criteria criteria = Criteria.where("rideDate");
        if (start != null) {
            criteria = criteria.gte(start);
        }
        if (end != null) {
            criteria = criteria.lte(end);
        }
        return mapRides(find(criteria));
    }

    public List<RideResponse> sortByFare(String order) {
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Query query = new Query().with(Sort.by(direction, "fareAmount"));
        return mapRides(mongoTemplate.find(query, Ride.class));
    }

    public List<RideResponse> ridesForUser(String userId) {
        return mapRides(find(Criteria.where("userId").is(userId)));
    }

    public List<RideResponse> ridesForUserByStatus(String userId, String status) {
        Criteria criteria = new Criteria().andOperator(
                Criteria.where("userId").is(userId),
                Criteria.where("status").is(status)
        );
        return mapRides(find(criteria));
    }

    public List<RideResponse> driverActiveRides(String driverId) {
        Criteria criteria = new Criteria().andOperator(
                Criteria.where("driverId").is(driverId),
                Criteria.where("status").is("ACCEPTED")
        );
        return mapRides(find(criteria));
    }

    public List<RideResponse> filterStatusWithSearch(String status, String search) {
        List<Criteria> andCriteria = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            andCriteria.add(Criteria.where("status").is(status));
        }
        if (search != null && !search.isBlank()) {
            andCriteria.add(new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(search, "i"),
                    Criteria.where("dropLocation").regex(search, "i")
            ));
        }
        Criteria criteria = andCriteria.isEmpty() ? new Criteria() : new Criteria().andOperator(andCriteria);
        return mapRides(find(criteria));
    }

    public List<RideResponse> advancedSearch(String search, String status, String sortField, String order, int page, int size) {
        List<Criteria> criteriaList = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(search, "i"),
                    Criteria.where("dropLocation").regex(search, "i")
            ));
        }
        if (status != null && !status.isBlank()) {
            criteriaList.add(Criteria.where("status").is(status));
        }
        Criteria criteria = criteriaList.isEmpty() ? new Criteria() : new Criteria().andOperator(criteriaList);
        Query query = new Query(criteria);

        // Filter out blank strings before applying default
        String sortKey = Optional.ofNullable(sortField)
                .filter(s -> !s.isBlank())
                .orElse("fareAmount");
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        query.with(Sort.by(direction, sortKey));
        query.with(PageRequest.of(page, size));

        return mapRides(mongoTemplate.find(query, Ride.class));
    }

    public List<RideResponse> ridesOnDate(LocalDate date) {
        return mapRides(find(Criteria.where("rideDate").is(date)));
    }

    private List<Ride> find(Criteria criteria) {
        Query query = criteria == null ? new Query() : new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    private List<RideResponse> mapRides(List<Ride> rides) {
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }
}

