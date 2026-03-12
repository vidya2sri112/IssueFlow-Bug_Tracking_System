package com.issueflow.dao;

import com.issueflow.model.ActivityLog;
import com.issueflow.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ActivityLogDAO – JDBC data access for the activity_logs table.
 */
public class ActivityLogDAO {

    public List<ActivityLog> getLogsByBug(int bugId) {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT al.log_id, al.bug_id, al.user_id, u.name AS user_name, al.action, al.created_at " +
                     "FROM activity_logs al JOIN users u ON al.user_id = u.user_id " +
                     "WHERE al.bug_id = ? ORDER BY al.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bugId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<ActivityLog> getRecentLogs(int limit) {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT al.log_id, al.bug_id, al.user_id, u.name AS user_name, al.action, al.created_at " +
                     "FROM activity_logs al JOIN users u ON al.user_id = u.user_id " +
                     "ORDER BY al.created_at DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Inserts an activity log entry and returns the generated log_id, or -1 on failure.
     */
    public int addLog(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (bug_id, user_id, action) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getBugId());
            ps.setInt(2, log.getUserId());
            ps.setString(3, log.getAction());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog al = new ActivityLog();
        al.setLogId(rs.getInt("log_id"));
        al.setBugId(rs.getInt("bug_id"));
        al.setUserId(rs.getInt("user_id"));
        al.setUserName(rs.getString("user_name"));
        al.setAction(rs.getString("action"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) al.setCreatedAt(ts.toLocalDateTime());
        return al;
    }
}
