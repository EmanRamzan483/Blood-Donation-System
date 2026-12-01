package com.blooddonation.database.sql;

import com.blooddonation.models.BloodRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for BloodRequest table.
 */
public class BloodRequestDAO {
    private static final Logger logger = LoggerFactory.getLogger(BloodRequestDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(BloodRequest req) throws SQLException {
        String sql = "INSERT INTO BloodRequest (HospitalID, BloodGroupID, UnitsRequired, RequestDate, UrgencyLevel, Status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"REQUESTID"})) {
            ps.setInt(1, req.getHospitalId());
            ps.setInt(2, req.getBloodGroupId());
            ps.setInt(3, req.getUnitsRequired());
            ps.setTimestamp(4, Timestamp.valueOf(req.getRequestDate()));
            ps.setString(5, req.getUrgencyLevel());
            ps.setString(6, req.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public BloodRequest getById(int requestId) throws SQLException {
        String sql = "SELECT br.*, h.HospitalName, bg.BloodGroupName " +
                     "FROM BloodRequest br JOIN Hospital h ON br.HospitalID = h.HospitalID " +
                     "JOIN BloodGroup bg ON br.BloodGroupID = bg.BloodGroupID WHERE br.RequestID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<BloodRequest> getAll() throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT br.*, h.HospitalName, bg.BloodGroupName " +
                     "FROM BloodRequest br JOIN Hospital h ON br.HospitalID = h.HospitalID " +
                     "JOIN BloodGroup bg ON br.BloodGroupID = bg.BloodGroupID ORDER BY br.RequestDate DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<BloodRequest> search(String hospital, String bloodGroup, String urgency, String status) throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT br.*, h.HospitalName, bg.BloodGroupName " +
            "FROM BloodRequest br JOIN Hospital h ON br.HospitalID = h.HospitalID " +
            "JOIN BloodGroup bg ON br.BloodGroupID = bg.BloodGroupID WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (hospital != null && !hospital.isBlank()) {
            sql.append(" AND UPPER(h.HospitalName) LIKE ?");
            params.add("%" + hospital.toUpperCase() + "%");
        }
        if (bloodGroup != null && !bloodGroup.isBlank() && !bloodGroup.equals("All")) {
            sql.append(" AND bg.BloodGroupName = ?");
            params.add(bloodGroup);
        }
        if (urgency != null && !urgency.isBlank() && !urgency.equals("All")) {
            sql.append(" AND br.UrgencyLevel = ?");
            params.add(urgency);
        }
        if (status != null && !status.isBlank() && !status.equals("All")) {
            sql.append(" AND br.Status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY br.RequestDate DESC");
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<BloodRequest> getByHospitalId(int hospitalId) throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT br.*, h.HospitalName, bg.BloodGroupName " +
                     "FROM BloodRequest br JOIN Hospital h ON br.HospitalID = h.HospitalID " +
                     "JOIN BloodGroup bg ON br.BloodGroupID = bg.BloodGroupID " +
                     "WHERE br.HospitalID = ? ORDER BY br.RequestDate DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hospitalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void updateStatus(int requestId, String status) throws SQLException {
        String sql = "UPDATE BloodRequest SET Status = ? WHERE RequestID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int requestId) throws SQLException {
        String sql = "DELETE FROM BloodRequest WHERE RequestID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public int getPendingCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM BloodRequest WHERE Status IN ('Pending','Partial')");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    private BloodRequest mapRow(ResultSet rs) throws SQLException {
        BloodRequest req = new BloodRequest();
        req.setRequestId(rs.getInt("REQUESTID"));
        req.setHospitalId(rs.getInt("HOSPITALID"));
        req.setBloodGroupId(rs.getInt("BLOODGROUPID"));
        req.setUnitsRequired(rs.getInt("UNITSREQUIRED"));
        Timestamp ts = rs.getTimestamp("REQUESTDATE");
        if (ts != null) req.setRequestDate(ts.toLocalDateTime());
        req.setUrgencyLevel(rs.getString("URGENCYLEVEL"));
        req.setStatus(rs.getString("STATUS"));
        req.setHospitalName(rs.getString("HOSPITALNAME"));
        req.setBloodGroupName(rs.getString("BLOODGROUPNAME"));
        return req;
    }
}
