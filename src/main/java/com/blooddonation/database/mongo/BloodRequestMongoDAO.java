package com.blooddonation.database.mongo;

import com.blooddonation.models.BloodRequest;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * MongoDB DAO for bloodRequests collection.
 */
public class BloodRequestMongoDAO {
    private static final Logger logger = LoggerFactory.getLogger(BloodRequestMongoDAO.class);
    private final MongoCollection<Document> collection;

    public BloodRequestMongoDAO() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db != null ? db.getCollection("bloodRequests") : null;
    }

    public void upsert(BloodRequest req) {
        if (collection == null) return;
        try {
            Document doc = new Document("sqlId", req.getRequestId())
                    .append("hospitalName", req.getHospitalName())
                    .append("bloodGroupName", req.getBloodGroupName())
                    .append("unitsRequired", req.getUnitsRequired())
                    .append("urgencyLevel", req.getUrgencyLevel())
                    .append("status", req.getStatus())
                    .append("updatedAt", new Date());
            if (req.getRequestDate() != null)
                doc.append("requestDate", java.sql.Timestamp.valueOf(req.getRequestDate()));
            collection.updateOne(
                    Filters.eq("sqlId", req.getRequestId()),
                    new Document("$set", doc).append("$setOnInsert", new Document("createdAt", new Date())),
                    new com.mongodb.client.model.UpdateOptions().upsert(true)
            );
        } catch (Exception e) {
            logger.error("MongoDB upsert bloodRequest error: {}", e.getMessage());
        }
    }

    public List<Document> findAll() {
        List<Document> list = new ArrayList<>();
        if (collection == null) return list;
        collection.find().into(list);
        return list;
    }

    public void deleteBySqlId(int sqlId) {
        if (collection == null) return;
        collection.deleteOne(Filters.eq("sqlId", sqlId));
    }

    public void deleteAll() {
        if (collection == null) return;
        collection.deleteMany(new Document());
    }
}
