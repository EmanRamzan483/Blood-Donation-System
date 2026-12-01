package com.blooddonation.database.sql;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;

/**
 * Executes the mandatory SQL queries (subqueries, set operations, joins).
 */
public class QueryDAO {
    private static final Logger logger = LoggerFactory.getLogger(QueryDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    /**
     * Query 1 – Subquery:
     * Find donors whose total donated units exceed the average across all donors.
     */
    public List<Map<String, Object>> getDonorsAboveAverageDonations() throws SQLException {
        String sql =
            "SELECT u.Name, bg.BloodGroupName, SUM(dn.UnitsDonated) AS TotalUnits " +
            "FROM Donor d " +
            "JOIN Users u ON d.UserID = u.UserID " +
            "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
            "JOIN Donation dn ON d.DonorID = dn.DonorID " +
            "WHERE dn.Status = 'Successful' " +
            "GROUP BY u.Name, bg.BloodGroupName " +
            "HAVING SUM(dn.UnitsDonated) > (SELECT AVG(TotalPerDonor) FROM " +
            "    (SELECT SUM(UnitsDonated) AS TotalPerDonor FROM Donation WHERE Status = 'Successful' GROUP BY DonorID)) " +
            "ORDER BY TotalUnits DESC";
        return executeQuery(sql);
    }

    /**
     * Query 2 – UNION:
     * Get all active donors and hospitals in the system.
     */
    public List<Map<String, Object>> getActiveUsersUnion() throws SQLException {
        String sql =
            "SELECT u.Name, 'Donor' AS Role, bg.BloodGroupName AS Detail " +
            "FROM Donor d JOIN Users u ON d.UserID = u.UserID " +
            "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
            "WHERE d.AvailabilityStatus = 'Available' " +
            "UNION " +
            "SELECT u.Name, 'Hospital' AS Role, h.ContactNo AS Detail " +
            "FROM Hospital h JOIN Users u ON h.UserID = u.UserID " +
            "ORDER BY Role, Name";
        return executeQuery(sql);
    }

    /**
     * Query 3 – INTERSECT:
     * Blood groups that have available donors AND pending blood requests.
     */
    public List<Map<String, Object>> getBloodGroupsWithDonorsAndRequests() throws SQLException {
        String sql =
            "SELECT bg.BloodGroupName " +
            "FROM BloodGroup bg JOIN Donor d ON bg.BloodGroupID = d.BloodGroupID " +
            "WHERE d.AvailabilityStatus = 'Available' " +
            "INTERSECT " +
            "SELECT bg.BloodGroupName " +
            "FROM BloodGroup bg JOIN BloodRequest br ON bg.BloodGroupID = br.BloodGroupID " +
            "WHERE br.Status IN ('Pending', 'Partial')";
        return executeQuery(sql);
    }

    /**
     * Query 4 – Complex JOIN:
     * For each hospital, list donors who fulfilled requests with total units.
     */
    public List<Map<String, Object>> getHospitalDonorFulfillmentReport() throws SQLException {
        String sql =
            "SELECT h.HospitalName, u.Name AS DonorName, bg.BloodGroupName, " +
            "SUM(dn.UnitsDonated) AS TotalUnitsFulfilled, COUNT(dn.DonationID) AS DonationCount " +
            "FROM Hospital h " +
            "JOIN BloodRequest br ON h.HospitalID = br.HospitalID " +
            "JOIN Donation dn ON br.RequestID = dn.RequestID " +
            "JOIN Donor d ON dn.DonorID = d.DonorID " +
            "JOIN Users u ON d.UserID = u.UserID " +
            "JOIN BloodGroup bg ON d.BloodGroupID = bg.BloodGroupID " +
            "WHERE dn.Status = 'Successful' " +
            "GROUP BY h.HospitalName, u.Name, bg.BloodGroupName " +
            "ORDER BY h.HospitalName, TotalUnitsFulfilled DESC";
        return executeQuery(sql);
    }

    /**
     * Execute a custom SQL query and return results as list of maps.
     */
    public List<Map<String, Object>> executeCustomQuery(String sql) throws SQLException {
        return executeQuery(sql);
    }

    private List<Map<String, Object>> executeQuery(String sql) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= cols; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                results.add(row);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return results;
    }

    public String[] getColumnLabels(String sql) throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            String[] labels = new String[meta.getColumnCount()];
            for (int i = 0; i < labels.length; i++) labels[i] = meta.getColumnLabel(i + 1);
            return labels;
        } finally {
            pool.releaseConnection(conn);
        }
    }
}
