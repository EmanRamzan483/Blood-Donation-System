package com.blooddonation.database.sql;

import com.blooddonation.models.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Location table.
 */
public class LocationDAO {
    private static final Logger logger = LoggerFactory.getLogger(LocationDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Location loc) throws SQLException {
        String sql = "INSERT INTO Location (City, Area) VALUES (?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"LOCATIONID"})) {
            ps.setString(1, loc.getCity());
            ps.setString(2, loc.getArea());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public Location getById(int id) throws SQLException {
        String sql = "SELECT * FROM Location WHERE LocationID = ?";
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

    public List<Location> getAll() throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = "SELECT * FROM Location ORDER BY City, Area";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<String> getAllCities() throws SQLException {
        List<String> cities = new ArrayList<>();
        String sql = "SELECT DISTINCT City FROM Location ORDER BY City";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cities.add(rs.getString("CITY"));
        } finally {
            pool.releaseConnection(conn);
        }
        return cities;
    }

    private Location mapRow(ResultSet rs) throws SQLException {
        return new Location(rs.getInt("LOCATIONID"), rs.getString("CITY"), rs.getString("AREA"));
    }
}
