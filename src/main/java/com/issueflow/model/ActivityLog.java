package com.issueflow.model;

import java.time.LocalDateTime;

/**
 * ActivityLog model – maps to the activity_logs table.
 * Includes userName (fetched via JOIN, not a stored column).
 */
public class ActivityLog {
    private int logId;
    private int bugId;
    private int userId;
    private String userName;  // from JOIN with users
    private String action;
    private LocalDateTime createdAt;

    public ActivityLog() {}

    // Getters and Setters
    public int getLogId()               { return logId; }
    public void setLogId(int v)         { this.logId = v; }

    public int getBugId()               { return bugId; }
    public void setBugId(int v)         { this.bugId = v; }

    public int getUserId()              { return userId; }
    public void setUserId(int v)        { this.userId = v; }

    public String getUserName()         { return userName; }
    public void setUserName(String v)   { this.userName = v; }

    public String getAction()           { return action; }
    public void setAction(String v)     { this.action = v; }

    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    @Override
    public String toString() {
        return "ActivityLog{logId=" + logId + ", bugId=" + bugId +
               ", user='" + userName + "', action='" + action + "'}";
    }
}
