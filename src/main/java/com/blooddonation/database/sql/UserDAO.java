package com.blooddonation.database.sql;

import com.blooddonation.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Users table.
 */
public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(User user) throws SQLException {
        String sql = "INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"USERID"})) {
            ps.setString(1, user.getName());
            ps.setInt(2, user.getAge());
            ps.setString(3, user.getGender());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getAddress());
            ps.setString(7, user.getUserType());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public User getById(int userId) throws SQLException {
        String sql = "SELECT * FROM Users WHERE UserID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public User getByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM Users WHERE Email = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<User> getAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM Users ORDER BY UserID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(User user) throws SQLException {
        String sql = "UPDATE Users SET Name=?, Age=?, Gender=?, Phone=?, Email=?, Address=? WHERE UserID=?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setInt(2, user.getAge());
            ps.setString(3, user.getGender());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getAddress());
            ps.setInt(7, user.getUserId());
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int userId) throws SQLException {
        String sql = "DELETE FROM Users WHERE UserID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE Email = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return false;
    }

    public boolean existsByPhone(String phone) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE Phone = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return false;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("USERID"));
        u.setName(rs.getString("NAME"));
        u.setAge(rs.getInt("AGE"));
        u.setGender(rs.getString("GENDER"));
        u.setPhone(rs.getString("PHONE"));
        u.setEmail(rs.getString("EMAIL"));
        u.setAddress(rs.getString("ADDRESS"));
        u.setUserType(rs.getString("USERTYPE"));
        return u;
    }
}
