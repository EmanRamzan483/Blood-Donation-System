package com.blooddonation.database.sql;

import com.blooddonation.models.BloodGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for BloodGroup table.
 */
public class BloodGroupDAO {
    private static final Logger logger = LoggerFactory.getLogger(BloodGroupDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(BloodGroup bg) throws SQLException {
        String sql = "INSERT INTO BloodGroup (BloodGroupName) VALUES (?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"BLOODGROUPID"})) {
            ps.setString(1, bg.getBloodGroupName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public BloodGroup getById(int id) throws SQLException {
        String sql = "SELECT * FROM BloodGroup WHERE BloodGroupID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public BloodGroup getByName(String name) throws SQLException {
        String sql = "SELECT * FROM BloodGroup WHERE BloodGroupName = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<BloodGroup> getAll() throws SQLException {
        List<BloodGroup> list = new ArrayList<>();
        String sql = "SELECT * FROM BloodGroup ORDER BY BloodGroupID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    private BloodGroup mapRow(ResultSet rs) throws SQLException {
        return new BloodGroup(rs.getInt("BLOODGROUPID"), rs.getString("BLOODGROUPNAME"));
    }
}
