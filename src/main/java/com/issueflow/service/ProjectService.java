package com.issueflow.service;

import com.issueflow.dao.ProjectDAO;
import com.issueflow.model.Project;
import java.util.List;

public class ProjectService {
    private ProjectDAO projectDAO = new ProjectDAO();

    public Project getProjectById(int projectId) {
        return projectDAO.getProjectById(projectId);
    }

    public List<Project> getAllProjects() {
        return projectDAO.getAllProjects();
    }

    public List<Project> getProjectsByUser(int userId) {
        return projectDAO.getProjectsByUser(userId);
    }

    public int createProject(String name, String description, int createdBy) {
        if (name == null || name.isEmpty() || createdBy <= 0) {
            return -1;
        }

        Project project = new Project();
        project.setProjectName(name);
        project.setDescription(description);
        project.setCreatedBy(createdBy);
        project.setStatus("Active");

        return projectDAO.addProject(project);
    }

    public boolean updateProject(Project project) {
        if (project == null || project.getProjectId() <= 0) {
            return false;
        }
        return projectDAO.updateProject(project);
    }

    public boolean deleteProject(int projectId) {
        if (projectId <= 0) {
            return false;
        }
        return projectDAO.deleteProject(projectId);
    }

    public boolean addUserToProject(int projectId, int userId) {
        if (projectId <= 0 || userId <= 0) {
            return false;
        }
        return projectDAO.addUserToProject(projectId, userId);
    }

    public boolean removeUserFromProject(int projectId, int userId) {
        if (projectId <= 0 || userId <= 0) {
            return false;
        }
        return projectDAO.removeUserFromProject(projectId, userId);
    }
}
