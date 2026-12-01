package com.blooddonation.database.sql;

import com.blooddonation.models.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Notification table.
 */
public class NotificationDAO {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDAO.class);
    private final OracleConnection pool = OracleConnection.getInstance();

    public int create(Notification n) throws SQLException {
        String sql = "INSERT INTO Notification (UserID, RequestID, Message, DateSent, IsRead) VALUES (?, ?, ?, ?, 0)";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[]{"NOTIFICATIONID"})) {
            ps.setInt(1, n.getUserId());
            if (n.getRequestId() != null) ps.setInt(2, n.getRequestId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, n.getMessage());
            ps.setTimestamp(4, Timestamp.valueOf(n.getDateSent()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return -1;
    }

    public List<Notification> getByUserId(int userId) throws SQLException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT n.*, u.Name FROM Notification n JOIN Users u ON n.UserID = u.UserID " +
                     "WHERE n.UserID = ? ORDER BY n.DateSent DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Notification> getAll() throws SQLException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT n.*, u.Name FROM Notification n JOIN Users u ON n.UserID = u.UserID ORDER BY n.DateSent DESC";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            pool.releaseConnection(conn);
        }
        return list;
    }

    public int getUnreadCount() throws SQLException {
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Notification WHERE IsRead = 0");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    public void markAsRead(int notificationId) throws SQLException {
        String sql = "UPDATE Notification SET IsRead = 1 WHERE NotificationID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void markAllAsRead() throws SQLException {
        String sql = "UPDATE Notification SET IsRead = 1 WHERE IsRead = 0";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public void delete(int notificationId) throws SQLException {
        String sql = "DELETE FROM Notification WHERE NotificationID = ?";
        Connection conn = pool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("NOTIFICATIONID"));
        n.setUserId(rs.getInt("USERID"));
        int rid = rs.getInt("REQUESTID");
        if (!rs.wasNull()) n.setRequestId(rid);
        n.setMessage(rs.getString("MESSAGE"));
        Timestamp ts = rs.getTimestamp("DATESENT");
        if (ts != null) n.setDateSent(ts.toLocalDateTime());
        n.setRead(rs.getInt("ISREAD") == 1);
        n.setUserName(rs.getString("NAME"));
        return n;
    }
}
