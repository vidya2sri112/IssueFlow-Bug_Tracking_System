package com.issueflow.dao;

import com.issueflow.model.Comment;
import com.issueflow.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CommentDAO – JDBC data access for the comments table.
 */
public class CommentDAO {

    public List<Comment> getCommentsByBug(int bugId) {
        List<Comment> list = new ArrayList<>();
        String sql = "SELECT c.comment_id, c.bug_id, c.user_id, u.name AS user_name, u.role AS user_role, " +
                     "c.comment_text, c.created_at " +
                     "FROM comments c JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.bug_id = ? ORDER BY c.created_at ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bugId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Inserts a comment and returns the generated comment_id, or -1 on failure.
     */
    public int addComment(Comment comment) {
        String sql = "INSERT INTO comments (bug_id, user_id, comment_text) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, comment.getBugId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getCommentText());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean deleteComment(int commentId) {
        String sql = "DELETE FROM comments WHERE comment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Comment mapRow(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setCommentId(rs.getInt("comment_id"));
        c.setBugId(rs.getInt("bug_id"));
        c.setUserId(rs.getInt("user_id"));
        c.setUserName(rs.getString("user_name"));
        c.setUserRole(rs.getString("user_role"));
        c.setCommentText(rs.getString("comment_text"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
        return c;
    }
}
