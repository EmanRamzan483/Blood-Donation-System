package com.blooddonation.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Executes the mandatory MongoDB MQL aggregation queries.
 */
public class MongoQueryDAO {
    private static final Logger logger = LoggerFactory.getLogger(MongoQueryDAO.class);
    private final MongoDatabase db;

    public MongoQueryDAO() {
        this.db = MongoDBConnection.getInstance().getDatabase();
    }

    /**
     * Query 1 – $lookup aggregation:
     * Find donors with a given blood group and their complete donation history.
     */
    public List<Document> getDonorDonationHistory(String bloodGroupName) {
        List<Document> results = new ArrayList<>();
        if (db == null) return results;
        try {
            MongoCollection<Document> donors = db.getCollection("donors");
            List<Bson> pipeline = Arrays.asList(
                // Match blood group by name (denormalised field we store during upsert)
                Aggregates.lookup("donations", "sqlId", "donorId", "donationHistory"),
                // Filter by blood group name stored in joined user data
                Aggregates.lookup("users", "sqlId", "sqlId", "userInfo"),
                Aggregates.match(Filters.eq("bloodGroupName", bloodGroupName)),
                Aggregates.sort(Sorts.descending("updatedAt"))
            );
            donors.aggregate(pipeline).into(results);
        } catch (Exception e) {
            logger.error("MongoQuery 1 error: {}", e.getMessage());
        }
        return results;
    }

    /**
     * Query 2 – $group + $sum:
     * Group blood requests by urgency level, count them, and total units.
     */
    public List<Document> getRequestsByUrgencyLevel() {
        List<Document> results = new ArrayList<>();
        if (db == null) return results;
        try {
            MongoCollection<Document> requests = db.getCollection("bloodRequests");
            List<Bson> pipeline = Arrays.asList(
                Aggregates.group(
                    "$urgencyLevel",
                    Accumulators.sum("count", 1),
                    Accumulators.sum("totalUnitsRequired", "$unitsRequired")
                ),
                new Document("$sort", new Document("_id", 1))
            );
            requests.aggregate(pipeline).into(results);
        } catch (Exception e) {
            logger.error("MongoQuery 2 error: {}", e.getMessage());
        }
        return results;
    }

    /**
     * Query 3 – Multi-stage $lookup + $group + $project:
     * For each hospital, calculate total units requested, donated, and show critical requests.
     */
    public List<Document> getHospitalBloodStatistics() {
        List<Document> results = new ArrayList<>();
        if (db == null) return results;
        try {
            MongoCollection<Document> requests = db.getCollection("bloodRequests");
            List<Bson> pipeline = Arrays.asList(
                // Join with donations
                Aggregates.lookup("donations", "sqlId", "requestId", "donationsList"),
                // Project computed fields
                new Document("$project", new Document()
                    .append("hospitalName", 1)
                    .append("urgencyLevel", 1)
                    .append("status", 1)
                    .append("unitsRequired", 1)
                    .append("totalUnitsDonated", new Document("$sum", "$donationsList.unitsDonated"))
                    .append("pendingUnits", new Document("$subtract",
                        Arrays.asList("$unitsRequired",
                            new Document("$ifNull", Arrays.asList(
                                new Document("$sum", "$donationsList.unitsDonated"), 0)))))
                    .append("isCritical", new Document("$eq", Arrays.asList("$urgencyLevel", "Critical")))
                ),
                // Group by hospital
                Aggregates.group(
                    "$hospitalName",
                    Accumulators.sum("totalRequests", 1),
                    Accumulators.sum("totalUnitsRequested", "$unitsRequired"),
                    Accumulators.sum("totalUnitsDonated", "$totalUnitsDonated"),
                    Accumulators.sum("criticalRequests",
                        new Document("$cond", Arrays.asList("$isCritical", 1, 0)))
                ),
                new Document("$sort", new Document("totalUnitsRequested", -1))
            );
            requests.aggregate(pipeline).into(results);
        } catch (Exception e) {
            logger.error("MongoQuery 3 error: {}", e.getMessage());
        }
        return results;
    }

    /**
     * Execute a raw MQL pipeline on a given collection (for custom query console).
     */
    public List<Document> executeCustomPipeline(String collectionName, String pipelineJson) {
        List<Document> results = new ArrayList<>();
        if (db == null) return results;
        try {
            MongoCollection<Document> col = db.getCollection(collectionName);
            List<Document> pipeline = (List<Document>) Document.parse("{\"pipeline\":" + pipelineJson + "}").get("pipeline");
            col.aggregate(pipeline).into(results);
        } catch (Exception e) {
            logger.error("Custom MQL error: {}", e.getMessage());
            results.add(new Document("error", e.getMessage()));
        }
        return results;
    }
}
