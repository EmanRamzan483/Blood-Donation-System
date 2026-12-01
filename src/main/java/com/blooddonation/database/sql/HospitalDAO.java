package com.blooddonation.database.sql;

import com.blooddonation.models.Hospital;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Hospital table.
 */
public class HospitalDAO {
    private static final Logger logger = LoggerFactory.getLogger(HospitalDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Hospital hospital) throws SQLException {
        String sql = "INSERT INTO Hospital (UserID, LocationID, HospitalName, ContactNo) VALUES (?, ?, ?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"HOSPITALID"})) {
            ps.setInt(1, hospital.getUserId());
            ps.setInt(2, hospital.getLocationId());
            ps.setString(3, hospital.getHospitalName());
            ps.setString(4, hospital.getContactNo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public Hospital getById(int hospitalId) throws SQLException {
        String sql = "SELECT h.*, u.Email, u.Address, l.City, l.Area " +
                     "FROM Hospital h JOIN Users u ON h.UserID = u.UserID " +
                     "JOIN Location l ON h.LocationID = l.LocationID WHERE h.HospitalID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hospitalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<Hospital> getAll() throws SQLException {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT h.*, u.Email, u.Address, l.City, l.Area " +
                     "FROM Hospital h JOIN Users u ON h.UserID = u.UserID " +
                     "JOIN Location l ON h.LocationID = l.LocationID ORDER BY h.HospitalID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Hospital> search(String query) throws SQLException {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT h.*, u.Email, u.Address, l.City, l.Area " +
                     "FROM Hospital h JOIN Users u ON h.UserID = u.UserID " +
                     "JOIN Location l ON h.LocationID = l.LocationID " +
                     "WHERE UPPER(h.HospitalName) LIKE ? OR UPPER(l.City) LIKE ? ORDER BY h.HospitalID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String p = "%" + query.toUpperCase() + "%";
            ps.setString(1, p); ps.setString(2, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(Hospital hospital) throws SQLException {
        String sql = "UPDATE Hospital SET LocationID=?, HospitalName=?, ContactNo=? WHERE HospitalID=?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hospital.getLocationId());
            ps.setString(2, hospital.getHospitalName());
            ps.setString(3, hospital.getContactNo());
            ps.setInt(4, hospital.getHospitalId());
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int hospitalId) throws SQLException {
        String sql = "DELETE FROM Hospital WHERE HospitalID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hospitalId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public int getTotalCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Hospital");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    private Hospital mapRow(ResultSet rs) throws SQLException {
        Hospital h = new Hospital();
        h.setHospitalId(rs.getInt("HOSPITALID"));
        h.setUserId(rs.getInt("USERID"));
        h.setLocationId(rs.getInt("LOCATIONID"));
        h.setHospitalName(rs.getString("HOSPITALNAME"));
        h.setContactNo(rs.getString("CONTACTNO"));
        h.setUserEmail(rs.getString("EMAIL"));
        h.setUserAddress(rs.getString("ADDRESS"));
        h.setCity(rs.getString("CITY"));
        h.setArea(rs.getString("AREA"));
        return h;
    }
}
