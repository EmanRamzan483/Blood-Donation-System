package com.blooddonation.database.sql;

import com.blooddonation.models.Admin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Admin table.
 */
public class AdminDAO {
    private static final Logger logger = LoggerFactory.getLogger(AdminDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Admin admin) throws SQLException {
        String sql = "INSERT INTO Admin (UserID, AccessLevel) VALUES (?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"ADMINID"})) {
            ps.setInt(1, admin.getUserId());
            ps.setString(2, admin.getAccessLevel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public Admin getById(int adminId) throws SQLException {
        String sql = "SELECT a.*, u.Name, u.Email FROM Admin a JOIN Users u ON a.UserID = u.UserID WHERE a.AdminID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<Admin> getAll() throws SQLException {
        List<Admin> list = new ArrayList<>();
        String sql = "SELECT a.*, u.Name, u.Email FROM Admin a JOIN Users u ON a.UserID = u.UserID ORDER BY a.AdminID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(Admin admin) throws SQLException {
        String sql = "UPDATE Admin SET AccessLevel = ? WHERE AdminID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, admin.getAccessLevel());
            ps.setInt(2, admin.getAdminId());
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int adminId) throws SQLException {
        String sql = "DELETE FROM Admin WHERE AdminID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    private Admin mapRow(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setAdminId(rs.getInt("ADMINID"));
        a.setUserId(rs.getInt("USERID"));
        a.setAccessLevel(rs.getString("ACCESSLEVEL"));
        a.setUserName(rs.getString("NAME"));
        a.setUserEmail(rs.getString("EMAIL"));
        return a;
    }
}
