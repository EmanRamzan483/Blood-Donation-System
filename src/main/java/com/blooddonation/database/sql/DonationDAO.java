package com.blooddonation.database.sql;

import com.blooddonation.models.Donation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Donation table.
 */
public class DonationDAO {
    private static final Logger logger = LoggerFactory.getLogger(DonationDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Donation donation) throws SQLException {
        String sql = "INSERT INTO Donation (DonorID, RequestID, DonationDate, UnitsDonated, Status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"DONATIONID"})) {
            ps.setInt(1, donation.getDonorId());
            ps.setInt(2, donation.getRequestId());
            ps.setTimestamp(3, Timestamp.valueOf(donation.getDonationDate()));
            ps.setInt(4, donation.getUnitsDonated());
            ps.setString(5, donation.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public Donation getById(int donationId) throws SQLException {
        String sql = buildSelectBase() + " WHERE dn.DonationID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public List<Donation> getAll() throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = buildSelectBase() + " ORDER BY dn.DonationDate DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Donation> getByDonorId(int donorId) throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = buildSelectBase() + " WHERE dn.DonorID = ? ORDER BY dn.DonationDate DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Donation> getByRequestId(int requestId) throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = buildSelectBase() + " WHERE dn.RequestID = ? ORDER BY dn.DonationDate DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Donation> search(String donorName, String status) throws SQLException {
        List<Donation> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(buildSelectBase() + " WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (donorName != null && !donorName.isBlank()) {
            sql.append(" AND UPPER(u.Name) LIKE ?");
            params.add("%" + donorName.toUpperCase() + "%");
        }
        if (status != null && !status.isBlank() && !status.equals("All")) {
            sql.append(" AND dn.Status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY dn.DonationDate DESC");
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

    public void updateStatus(int donationId, String status) throws SQLException {
        String sql = "UPDATE Donation SET Status = ? WHERE DonationID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, donationId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int donationId) throws SQLException {
        String sql = "DELETE FROM Donation WHERE DonationID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donationId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public int getTotalCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Donation");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    private String buildSelectBase() {
        return "SELECT dn.*, u.Name AS DonorName, bg.BloodGroupName, h.HospitalName " +
               "FROM Donation dn " +
               "JOIN Donor d ON dn.DonorID = d.DonorID " +
               "JOIN Users u ON d.UserID = u.UserID " +
               "JOIN BloodRequest br ON dn.RequestID = br.RequestID " +
               "JOIN BloodGroup bg ON br.BloodGroupID = bg.BloodGroupID " +
               "JOIN Hospital h ON br.HospitalID = h.HospitalID";
    }

    private Donation mapRow(ResultSet rs) throws SQLException {
        Donation d = new Donation();
        d.setDonationId(rs.getInt("DONATIONID"));
        d.setDonorId(rs.getInt("DONORID"));
        d.setRequestId(rs.getInt("REQUESTID"));
        Timestamp ts = rs.getTimestamp("DONATIONDATE");
        if (ts != null) d.setDonationDate(ts.toLocalDateTime());
        d.setUnitsDonated(rs.getInt("UNITSDONATED"));
        d.setStatus(rs.getString("STATUS"));
        d.setDonorName(rs.getString("DONORNAME"));
        d.setBloodGroupName(rs.getString("BLOODGROUPNAME"));
        d.setHospitalName(rs.getString("HOSPITALNAME"));
        return d;
    }
}
