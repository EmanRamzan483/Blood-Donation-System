package com.blooddonation.database.mongo;

import com.blooddonation.models.Donor;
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
 * MongoDB DAO for donors collection.
 */
public class DonorMongoDAO {
    private static final Logger logger = LoggerFactory.getLogger(DonorMongoDAO.class);
    private final MongoCollection<Document> collection;

    public DonorMongoDAO() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db != null ? db.getCollection("donors") : null;
    }

    public void upsert(Donor donor) {
        if (collection == null) return;
        try {
            Document doc = new Document("sqlId", donor.getDonorId())
                .append("availabilityStatus", donor.getAvailabilityStatus())
                .append("updatedAt", new Date());
            if (donor.getLastDonationDate() != null)
                doc.append("lastDonationDate", java.sql.Date.valueOf(donor.getLastDonationDate()));
            collection.updateOne(
                Filters.eq("sqlId", donor.getDonorId()),
                new Document("$set", doc).append("$setOnInsert", new Document("createdAt", new Date())),
                new com.mongodb.client.model.UpdateOptions().upsert(true)
            );
        } catch (Exception e) {
            logger.error("MongoDB upsert donor error: {}", e.getMessage());
        }
    }

    public Document findBySqlId(int sqlId) {
        if (collection == null) return null;
        return collection.find(Filters.eq("sqlId", sqlId)).first();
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
