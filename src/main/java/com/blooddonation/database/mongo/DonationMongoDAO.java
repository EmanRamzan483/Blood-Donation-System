package com.blooddonation.database.mongo;

import com.blooddonation.models.Donation;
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
 * MongoDB DAO for donations collection.
 */
public class DonationMongoDAO {
    private static final Logger logger = LoggerFactory.getLogger(DonationMongoDAO.class);
    private final MongoCollection<Document> collection;

    public DonationMongoDAO() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db != null ? db.getCollection("donations") : null;
    }

    public void upsert(Donation donation) {
        if (collection == null) return;
        try {
            Document doc = new Document("sqlId", donation.getDonationId())
                    .append("donorName", donation.getDonorName())
                    .append("hospitalName", donation.getHospitalName())
                    .append("bloodGroupName", donation.getBloodGroupName())
                    .append("unitsDonated", donation.getUnitsDonated())
                    .append("status", donation.getStatus());
            if (donation.getDonationDate() != null)
                doc.append("donationDate", java.sql.Timestamp.valueOf(donation.getDonationDate()));
            collection.updateOne(
                    Filters.eq("sqlId", donation.getDonationId()),
                    new Document("$set", doc).append("$setOnInsert", new Document("createdAt", new Date())),
                    new com.mongodb.client.model.UpdateOptions().upsert(true)
            );
        } catch (Exception e) {
            logger.error("MongoDB upsert donation error: {}", e.getMessage());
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
