package com.blooddonation.database.sql;

import com.blooddonation.models.Donor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Donor table.
 */
public class DonorDAO {
    private static final Logger logger = LoggerFactory.getLogger(DonorDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Donor donor) throws SQLException {
        String sql = "INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (?, ?, ?, ?)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"DONORID"})) {
            ps.setInt(1, donor.getUserId());
            ps.setInt(2, donor.getBloodGroupId());
            ps.setString(3, donor.getAvailabilityStatus());
            if (donor.getLastDonationDate() != null)
                ps.setDate(4, Date.valueOf(donor.getLastDonationDate()));
            else
                ps.setNull(4, Types.DATE);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public Donor getById(int donorId) throws SQLException {
        String sql = "SELECT d.*, u.Name, u.Email, u.Phone, u.Address, u.Age, u.Gender, bg.BloodGroupName " +
                     "FROM Donor d " +
                     "JOIN Users u ON d.UserID = u.UserID " +
                     "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
                     "WHERE d.DonorID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    public Donor getByUserId(int userId) throws SQLException {
        String sql = "SELECT d.*, u.Name, u.Email, u.Phone, u.Address, u.Age, u.Gender, bg.BloodGroupName " +
                     "FROM Donor d " +
                     "JOIN Users u ON d.UserID = u.UserID " +
                     "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
                     "WHERE d.UserID = ?";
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

    public List<Donor> getAll() throws SQLException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT d.*, u.Name, u.Email, u.Phone, u.Address, u.Age, u.Gender, bg.BloodGroupName " +
                     "FROM Donor d " +
                     "JOIN Users u ON d.UserID = u.UserID " +
                     "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
                     "ORDER BY d.DonorID";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Donor> searchDonors(String name, String bloodGroup, String status) throws SQLException {
        List<Donor> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT d.*, u.Name, u.Email, u.Phone, u.Address, u.Age, u.Gender, bg.BloodGroupName " +
            "FROM Donor d JOIN Users u ON d.UserID = u.UserID " +
            "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (name != null && !name.isBlank()) {
            sql.append(" AND UPPER(u.Name) LIKE ?");
            params.add("%" + name.toUpperCase() + "%");
        }
        if (bloodGroup != null && !bloodGroup.isBlank() && !bloodGroup.equals("All")) {
            sql.append(" AND bg.BloodGroupName = ?");
            params.add(bloodGroup);
        }
        if (status != null && !status.isBlank() && !status.equals("All")) {
            sql.append(" AND d.AvailabilityStatus = ?");
            params.add(status);
        }
        sql.append(" ORDER BY d.DonorID");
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

    public List<Donor> getAvailableByBloodGroup(int bloodGroupId) throws SQLException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT d.*, u.Name, u.Email, u.Phone, u.Address, u.Age, u.Gender, bg.BloodGroupName " +
                     "FROM Donor d JOIN Users u ON d.UserID = u.UserID " +
                     "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
                     "WHERE d.BloodGroupID = ? AND d.AvailabilityStatus = 'Available' " +
                     "AND (d.LastDonationDate IS NULL OR d.LastDonationDate <= SYSDATE - 90)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bloodGroupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(Donor donor) throws SQLException {
        String sql = "UPDATE Donor SET BloodGroupID=?, AvailabilityStatus=?, LastDonationDate=? WHERE DonorID=?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donor.getBloodGroupId());
            ps.setString(2, donor.getAvailabilityStatus());
            if (donor.getLastDonationDate() != null)
                ps.setDate(3, Date.valueOf(donor.getLastDonationDate()));
            else
                ps.setNull(3, Types.DATE);
            ps.setInt(4, donor.getDonorId());
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int donorId) throws SQLException {
        String sql = "DELETE FROM Donor WHERE DonorID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public int getTotalCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Donor");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    public int getAvailableCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Donor WHERE AvailabilityStatus = 'Available'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    private Donor mapRow(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setDonorId(rs.getInt("DONORID"));
        d.setUserId(rs.getInt("USERID"));
        d.setBloodGroupId(rs.getInt("BLOODGROUPID"));
        d.setAvailabilityStatus(rs.getString("AVAILABILITYSTATUS"));
        Date ld = rs.getDate("LASTDONATIONDATE");
        if (ld != null) d.setLastDonationDate(ld.toLocalDate());
        d.setUserName(rs.getString("NAME"));
        d.setUserEmail(rs.getString("EMAIL"));
        d.setUserPhone(rs.getString("PHONE"));
        d.setUserAddress(rs.getString("ADDRESS"));
        d.setUserAge(rs.getInt("AGE"));
        d.setUserGender(rs.getString("GENDER"));
        d.setBloodGroupName(rs.getString("BLOODGROUPNAME"));
        return d;
    }
}
