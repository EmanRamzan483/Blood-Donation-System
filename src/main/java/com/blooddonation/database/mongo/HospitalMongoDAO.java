package com.blooddonation.database.mongo;

import com.blooddonation.models.Hospital;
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
 * MongoDB DAO for hospitals collection.
 */
public class HospitalMongoDAO {
    private static final Logger logger = LoggerFactory.getLogger(HospitalMongoDAO.class);
    private final MongoCollection<Document> collection;

    public HospitalMongoDAO() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db != null ? db.getCollection("hospitals") : null;
    }

    public void upsert(Hospital hospital) {
        if (collection == null) return;
        try {
            Document doc = new Document("sqlId", hospital.getHospitalId())
                    .append("hospitalName", hospital.getHospitalName())
                    .append("contactNo", hospital.getContactNo())
                    .append("city", hospital.getCity())
                    .append("area", hospital.getArea())
                    .append("updatedAt", new Date());
            collection.updateOne(
                    Filters.eq("sqlId", hospital.getHospitalId()),
                    new Document("$set", doc).append("$setOnInsert", new Document("createdAt", new Date())),
                    new com.mongodb.client.model.UpdateOptions().upsert(true)
            );
        } catch (Exception e) {
            logger.error("MongoDB upsert hospital error: {}", e.getMessage());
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
