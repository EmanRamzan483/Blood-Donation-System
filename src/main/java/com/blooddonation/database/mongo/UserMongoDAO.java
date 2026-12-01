package com.blooddonation.database.mongo;

import com.blooddonation.models.User;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * MongoDB DAO for users collection.
 */
public class UserMongoDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserMongoDAO.class);
    private final MongoCollection<Document> collection;

    public UserMongoDAO() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db != null ? db.getCollection("users") : null;
    }

    public void upsert(User user) {
        if (collection == null) return;
        try {
            Document doc = new Document("sqlId", user.getUserId())
                .append("name", user.getName())
                .append("age", user.getAge())
                .append("gender", user.getGender())
                .append("phone", user.getPhone())
                .append("email", user.getEmail())
                .append("address", user.getAddress())
                .append("userType", user.getUserType())
                .append("updatedAt", new Date());
            collection.updateOne(
                Filters.eq("sqlId", user.getUserId()),
                new Document("$set", doc).append("$setOnInsert", new Document("createdAt", new Date())),
                new com.mongodb.client.model.UpdateOptions().upsert(true)
            );
        } catch (Exception e) {
            logger.error("MongoDB upsert user error: {}", e.getMessage());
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
