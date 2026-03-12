package com.issueflow.model;

import java.time.LocalDateTime;

/**
 * Comment model – maps to the comments table.
 * Includes userName and userRole (fetched via JOIN, not stored columns).
 */
public class Comment {
    private int commentId;
    private int bugId;
    private int userId;
    private String userName;   // from JOIN with users
    private String userRole;   // from JOIN with users
    private String commentText;
    private LocalDateTime createdAt;

    public Comment() {}

    // Getters and Setters
    public int getCommentId()           { return commentId; }
    public void setCommentId(int v)     { this.commentId = v; }

    public int getBugId()               { return bugId; }
    public void setBugId(int v)         { this.bugId = v; }

    public int getUserId()              { return userId; }
    public void setUserId(int v)        { this.userId = v; }

    public String getUserName()         { return userName; }
    public void setUserName(String v)   { this.userName = v; }

    public String getUserRole()         { return userRole; }
    public void setUserRole(String v)   { this.userRole = v; }

    public String getCommentText()      { return commentText; }
    public void setCommentText(String v){ this.commentText = v; }

    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    @Override
    public String toString() {
        return "Comment{commentId=" + commentId + ", bugId=" + bugId +
               ", user='" + userName + "', text='" + commentText + "'}";
    }
}
