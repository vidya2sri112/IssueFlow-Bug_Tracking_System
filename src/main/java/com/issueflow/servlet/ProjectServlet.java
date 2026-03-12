package com.issueflow.servlet;

import com.issueflow.model.Project;
import com.issueflow.model.User;
import com.issueflow.service.ProjectService;
import com.issueflow.service.UserService;
import com.issueflow.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/projects/*")
public class ProjectServlet extends BaseServlet {

    private final ProjectService projectService = new ProjectService();
    private final UserService    userService    = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null) { sendError(resp, 401, "Unauthorized"); return; }

        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Project> projects = projectService.getAllProjects();
                List<Map<String,Object>> result = new ArrayList<>();
                for (Project p : projects) result.add(projectToMap(p, current));
                sendJson(resp, 200, JsonUtil.toJson(result));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Project p = projectService.getProjectById(id);
                if (p == null) { sendError(resp, 404, "Project not found"); return; }
                sendJson(resp, 200, JsonUtil.toJson(projectToMap(p, current)));
            }
        } catch (NumberFormatException e) { sendError(resp, 400, "Invalid project ID");
        } catch (Exception e) { e.printStackTrace(); sendError(resp, 500, e.getMessage()); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) { sendError(resp, 403, "Admin access required"); return; }
        try {
            Map<String,String> body = parseBody(req);
            // Support both "projectName" and "name"
            String name = body.containsKey("projectName") ? body.get("projectName") : body.get("name");
            String desc = body.containsKey("description") ? body.get("description") : "";
            if (name == null || name.trim().isEmpty()) { sendError(resp, 400, "Project name is required"); return; }
            int newId = projectService.createProject(name.trim(), desc != null ? desc : "", current.getUserId());
            if (newId > 0) sendJson(resp, 200, "{\"success\":true,\"projectId\":" + newId + ",\"message\":\"Project created\"}");
            else           sendError(resp, 500, "Failed to create project");
        } catch (Exception e) { e.printStackTrace(); sendError(resp, 500, e.getMessage()); }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) { sendError(resp, 403, "Admin access required"); return; }
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { sendError(resp, 400, "Project ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Project p = projectService.getProjectById(id);
            if (p == null) { sendError(resp, 404, "Project not found"); return; }
            Map<String,String> body = parseBody(req);
            if (body.containsKey("name")        && body.get("name")        != null) p.setProjectName(body.get("name"));
            if (body.containsKey("projectName") && body.get("projectName") != null) p.setProjectName(body.get("projectName"));
            if (body.containsKey("description") && body.get("description") != null) p.setDescription(body.get("description"));
            if (body.containsKey("status")      && body.get("status")      != null) p.setStatus(body.get("status"));
            boolean ok = projectService.updateProject(p);
            if (ok) sendJson(resp, 200, "{\"success\":true,\"message\":\"Project updated\"}");
            else    sendError(resp, 500, "Failed to update project");
        } catch (NumberFormatException e) { sendError(resp, 400, "Invalid project ID");
        } catch (Exception e) { e.printStackTrace(); sendError(resp, 500, e.getMessage()); }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) { sendError(resp, 403, "Admin access required"); return; }
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { sendError(resp, 400, "Project ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean ok = projectService.deleteProject(id);
            if (ok) sendJson(resp, 200, "{\"success\":true,\"message\":\"Project deleted\"}");
            else    sendError(resp, 500, "Failed to delete project");
        } catch (NumberFormatException e) { sendError(resp, 400, "Invalid project ID");
        } catch (Exception e) { e.printStackTrace(); sendError(resp, 500, e.getMessage()); }
    }

    private Map<String,Object> projectToMap(Project p, User viewer) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("projectId",   p.getProjectId());
        m.put("projectName", p.getProjectName());
        m.put("name",        p.getProjectName()); // alias for compatibility
        m.put("description", p.getDescription() != null ? p.getDescription() : "");
        m.put("status",      p.getStatus() != null ? p.getStatus() : "Active");
        m.put("createdDate", p.getCreatedDate() != null ? p.getCreatedDate().toString() : null);
        // Try to get creator name
        if (p.getCreatedBy() > 0) {
            m.put("createdBy", p.getCreatedBy());
            try {
                User creator = userService.getUserById(p.getCreatedBy());
                m.put("createdByName", creator != null ? creator.getName() : "Admin");
            } catch (Exception e) {
                m.put("createdByName", "Admin");
            }
        } else {
            m.put("createdByName", "Admin");
        }
        return m;
    }
}
