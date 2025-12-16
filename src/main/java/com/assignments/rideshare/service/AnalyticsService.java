package com.assignments.rideshare.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.Fields;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    private final MongoTemplate template;

    public AnalyticsService(MongoTemplate template) {
        this.template = template;
    }

    public List<Document> ridesPerDay() {
        Aggregation aggregation = newAggregation(
                group("rideDate").count().as("count"),
                project("count").and("_id").as("rideDate"),
                sort(Sort.Direction.ASC, "rideDate")
        );
        AggregationResults<Document> results = template.aggregate(aggregation, "rides", Document.class);
        return results.getMappedResults();
    }

    public Document driverSummary(String driverId) {
        MatchOperation match = match(Criteria.where("driverId").is(driverId));
        ProjectionOperation projection = project()
                .andInclude("driverId", "status", "fareAmount", "distanceKm");

        Aggregation aggregation = newAggregation(
                match,
                projection,
                group("driverId")
                        .count().as("totalRides")
                        .sum(ConditionalOperators.when(
                                ComparisonOperators.Eq.valueOf("status").equalToValue("COMPLETED"))
                                .then(1).otherwise(0)).as("completedRides")
                        .sum(ConditionalOperators.when(
                                ComparisonOperators.Eq.valueOf("status").equalToValue("CANCELLED"))
                                .then(1).otherwise(0)).as("cancelledRides")
                        .avg("distanceKm").as("avgDistance")
                        .sum("fareAmount").as("totalFare"),
                project("totalRides", "completedRides", "cancelledRides", "avgDistance", "totalFare")
                        .and(Fields.UNDERSCORE_ID).as("driverId")
        );
        Document result = template.aggregate(aggregation, "rides", Document.class).getUniqueMappedResult();
        
        // Return default document if no results found
        if (result == null) {
            Document defaultDoc = new Document();
            defaultDoc.put("driverId", driverId);
            defaultDoc.put("totalRides", 0);
            defaultDoc.put("completedRides", 0);
            defaultDoc.put("cancelledRides", 0);
            defaultDoc.put("avgDistance", null);
            defaultDoc.put("totalFare", 0.0);
            return defaultDoc;
        }
        
        return result;
    }

    public Document userSpending(String userId) {
        Aggregation aggregation = newAggregation(
                match(new Criteria().andOperator(
                        Criteria.where("userId").is(userId),
                        Criteria.where("status").is("COMPLETED")
                )),
                group("userId")
                        .sum("fareAmount").as("totalSpent")
                        .count().as("completedRides"),
                project("totalSpent", "completedRides").and(Fields.UNDERSCORE_ID).as("userId")
        );
        Document result = template.aggregate(aggregation, "rides", Document.class).getUniqueMappedResult();
        
        // Return default document if no results found
        if (result == null) {
            Document defaultDoc = new Document();
            defaultDoc.put("userId", userId);
            defaultDoc.put("totalSpent", 0.0);
            defaultDoc.put("completedRides", 0);
            return defaultDoc;
        }
        
        return result;
    }

    public List<Document> statusSummary() {
        Aggregation aggregation = newAggregation(
                group("status").count().as("count"),
                project("count").and(Fields.UNDERSCORE_ID).as("status")
        );
        return template.aggregate(aggregation, "rides", Document.class).getMappedResults();
    }
}

