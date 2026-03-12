package com.issueflow.model;

import java.time.LocalDateTime;

/**
 * Project model – maps to the projects table.
 */
public class Project {
    private int projectId;
    private String projectName;
    private String description;
    private int createdBy;
    private String status;
    private LocalDateTime createdDate;

    public Project() {}

    public Project(int projectId, String projectName, String description, int createdBy,
                   String status, LocalDateTime createdDate) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.description = description;
        this.createdBy = createdBy;
        this.status = status;
        this.createdDate = createdDate;
    }

    // Getters and Setters
    public int getProjectId()             { return projectId; }
    public void setProjectId(int v)       { this.projectId = v; }

    public String getProjectName()        { return projectName; }
    public void setProjectName(String v)  { this.projectName = v; }

    public String getDescription()        { return description; }
    public void setDescription(String v)  { this.description = v; }

    public int getCreatedBy()             { return createdBy; }
    public void setCreatedBy(int v)       { this.createdBy = v; }

    public String getStatus()             { return status; }
    public void setStatus(String v)       { this.status = v; }

    public LocalDateTime getCreatedDate()       { return createdDate; }
    public void setCreatedDate(LocalDateTime v) { this.createdDate = v; }

    @Override
    public String toString() {
        return "Project{projectId=" + projectId + ", projectName='" + projectName +
               "', status='" + status + "'}";
    }
}
