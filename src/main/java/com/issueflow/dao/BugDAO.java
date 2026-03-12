package com.issueflow.dao;

import com.issueflow.model.Bug;
import com.issueflow.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BugDAO {

    // Shared SELECT base – avoids repeating 16 columns in every query
    private static final String SELECT_BASE =
            "SELECT b.bug_id, b.bug_code, b.title, b.description, b.severity, b.priority, b.status, " +
            "b.project_id, p.project_name, " +
            "b.assigned_to, au.name AS assigned_name, " +
            "b.reported_by, ru.name AS reported_name, " +
            "b.screenshot, b.created_date, b.updated_date " +
            "FROM bugs b " +
            "LEFT JOIN projects p  ON b.project_id  = p.project_id " +
            "LEFT JOIN users au    ON b.assigned_to  = au.user_id " +
            "LEFT JOIN users ru    ON b.reported_by  = ru.user_id ";

    // ── Single bug by numeric PK ─────────────────────────────────────────────
    public Bug getBugById(int bugId) {
        String sql = SELECT_BASE + "WHERE b.bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bugId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRowToBug(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Single bug by code (IF-101) ──────────────────────────────────────────
    public Bug getBugByCode(String bugCode) {
        String sql = SELECT_BASE + "WHERE b.bug_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bugCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRowToBug(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── All bugs ─────────────────────────────────────────────────────────────
    public List<Bug> getAllBugs() {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            while (rs.next()) bugs.add(mapRowToBug(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Bugs by project ──────────────────────────────────────────────────────
    public List<Bug> getBugsByProject(int projectId) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.project_id = ? ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Bugs by status ───────────────────────────────────────────────────────
    public List<Bug> getBugsByStatus(String status) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.status = ? ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Bugs by severity ─────────────────────────────────────────────────────
    public List<Bug> getBugsBySeverity(String severity) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.severity = ? ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, severity);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Bugs assigned to a user ──────────────────────────────────────────────
    public List<Bug> getBugsByAssignee(int userId) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.assigned_to = ? ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Bugs reported by a user ──────────────────────────────────────────────
    public List<Bug> getBugsByReporter(int userId) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.reported_by = ? ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Full-text search (title, description, bug_code) ──────────────────────
    public List<Bug> searchBugs(String keyword) {
        List<Bug> bugs = new ArrayList<>();
        String sql = SELECT_BASE +
                "WHERE b.title LIKE ? OR b.description LIKE ? OR b.bug_code LIKE ? " +
                "ORDER BY b.created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String term = "%" + keyword + "%";
            stmt.setString(1, term);
            stmt.setString(2, term);
            stmt.setString(3, term);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) bugs.add(mapRowToBug(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bugs;
    }

    // ── Dashboard analytics ──────────────────────────────────────────────────

    /** Returns count of bugs grouped by status: { "Open": 5, "In Progress": 2, ... } */
    public java.util.Map<String, Integer> getCountByStatus() {
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS cnt FROM bugs GROUP BY status";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("status"), rs.getInt("cnt"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    /** Returns count of bugs grouped by severity. */
    public java.util.Map<String, Integer> getCountBySeverity() {
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT severity, COUNT(*) AS cnt FROM bugs GROUP BY severity";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("severity"), rs.getInt("cnt"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    /** Returns count of bugs per project: [ {projectId, projectName, count}, ... ] */
    public List<java.util.Map<String, Object>> getCountByProject() {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT p.project_id, p.project_name, COUNT(b.bug_id) AS cnt " +
                     "FROM projects p LEFT JOIN bugs b ON b.project_id = p.project_id " +
                     "GROUP BY p.project_id, p.project_name ORDER BY p.project_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            while (rs.next()) {
                java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                row.put("projectId",   rs.getInt("project_id"));
                row.put("projectName", rs.getString("project_name"));
                row.put("count",       rs.getInt("cnt"));
                list.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Insert ───────────────────────────────────────────────────────────────
    public int addBug(Bug bug) {
        String bugCode = generateBugCode(bug.getProjectId());
        String sql = "INSERT INTO bugs " +
                     "(bug_code, title, description, severity, priority, status, " +
                     "project_id, assigned_to, reported_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, bugCode);
            stmt.setString(2, bug.getTitle());
            stmt.setString(3, bug.getDescription());
            stmt.setString(4, bug.getSeverity());
            stmt.setString(5, bug.getPriority());
            stmt.setString(6, "Open");
            stmt.setInt(7, bug.getProjectId());
            stmt.setObject(8, bug.getAssignedTo());   // nullable
            stmt.setInt(9, bug.getReportedBy());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    // ── Updates ──────────────────────────────────────────────────────────────
    public boolean updateBugStatus(int bugId, String newStatus) {
        String sql = "UPDATE bugs SET status = ?, updated_date = CURRENT_TIMESTAMP WHERE bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, bugId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean assignBugToUser(int bugId, int userId) {
        String sql = "UPDATE bugs SET assigned_to = ?, updated_date = CURRENT_TIMESTAMP WHERE bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, bugId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean unassignBug(int bugId) {
        String sql = "UPDATE bugs SET assigned_to = NULL, updated_date = CURRENT_TIMESTAMP WHERE bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bugId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateBug(Bug bug) {
        String sql = "UPDATE bugs SET title = ?, description = ?, severity = ?, priority = ?, " +
                     "updated_date = CURRENT_TIMESTAMP WHERE bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bug.getTitle());
            stmt.setString(2, bug.getDescription());
            stmt.setString(3, bug.getSeverity());
            stmt.setString(4, bug.getPriority());
            stmt.setInt(5, bug.getBugId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Delete ───────────────────────────────────────────────────────────────
    public boolean deleteBug(int bugId) {
        String sql = "DELETE FROM bugs WHERE bug_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bugId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Generates a unique bug code like IF-101.
     * Uses a global max across all bugs (not per-project) so codes are never duplicated.
     */
    private String generateBugCode(int projectId) {
        String sql = "SELECT MAX(CAST(SUBSTRING(bug_code, 4) AS UNSIGNED)) AS max_num FROM bugs";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int max = rs.getInt("max_num");
                return "IF-" + (max + 1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "IF-1";
    }

    private Bug mapRowToBug(ResultSet rs) throws SQLException {
        Bug bug = new Bug();
        bug.setBugId(rs.getInt("bug_id"));
        bug.setBugCode(rs.getString("bug_code"));
        bug.setTitle(rs.getString("title"));
        bug.setDescription(rs.getString("description"));
        bug.setSeverity(rs.getString("severity"));
        bug.setPriority(rs.getString("priority"));
        bug.setStatus(rs.getString("status"));
        bug.setProjectId(rs.getInt("project_id"));
        trySet(() -> bug.setProjectName(rs.getString("project_name")));
        Object assignedTo = rs.getObject("assigned_to");
        bug.setAssignedTo(assignedTo != null ? ((Number) assignedTo).intValue() : null);
        trySet(() -> bug.setAssignedToName(rs.getString("assigned_name")));
        bug.setReportedBy(rs.getInt("reported_by"));
        trySet(() -> bug.setReportedByName(rs.getString("reported_name")));
        bug.setScreenshot(rs.getString("screenshot"));
        Timestamp created = rs.getTimestamp("created_date");
        if (created != null) bug.setCreatedDate(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_date");
        if (updated != null) bug.setUpdatedDate(updated.toLocalDateTime());
        return bug;
    }

    /** Silently ignore missing columns (e.g. when a join is omitted). */
    private void trySet(SqlRunnable r) {
        try { r.run(); } catch (SQLException ignored) {}
    }

    @FunctionalInterface
    private interface SqlRunnable {
        void run() throws SQLException;
    }
}
