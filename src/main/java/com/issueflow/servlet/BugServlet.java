package com.issueflow.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.issueflow.dao.ActivityLogDAO;
import com.issueflow.model.ActivityLog;
import com.issueflow.model.Bug;
import com.issueflow.model.User;
import com.issueflow.service.BugService;
import com.issueflow.util.GsonProvider;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/api/bugs/*")
public class BugServlet extends BaseServlet {
    private BugService     bugService     = new BugService();
    private ActivityLogDAO activityLogDAO = new ActivityLogDAO();
    private Gson           gson           = GsonProvider.get();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }

        String pathInfo  = request.getPathInfo();
        String projectId = request.getParameter("projectId");
        String status    = request.getParameter("status");
        String severity  = request.getParameter("severity");
        String search    = request.getParameter("search");

        try {
            // GET /api/bugs/{id}/logs  → activity log for a bug
            if (pathInfo != null && pathInfo.matches("^/\\d+/logs$")) {
                int bugId = Integer.parseInt(pathInfo.replaceAll("[^0-9]", ""));
                List<ActivityLog> logs = activityLogDAO.getLogsByBug(bugId);
                writeJson(response, logs);
                return;
            }

            // GET /api/bugs/{id}  or  /api/bugs/IF-101
            if (pathInfo != null && !pathInfo.equals("/")) {
                String idStr = pathInfo.replaceFirst("^/", "");
                Object result;
                try {
                    int bugId = Integer.parseInt(idStr);
                    result = bugService.getBugById(bugId);
                } catch (NumberFormatException e) {
                    result = bugService.getBugByCode(idStr.toUpperCase());
                }
                if (result == null) { sendJsonError(response, 404, "Bug not found"); return; }
                writeJson(response, result);
                return;
            }

            // GET /api/bugs  with optional query params
            List<Bug> bugs;
            if (search != null && !search.isEmpty()) {
                bugs = bugService.searchBugs(search);
            } else if (projectId != null && !projectId.isEmpty()) {
                bugs = bugService.getBugsByProject(Integer.parseInt(projectId));
            } else if (status != null && !status.isEmpty()) {
                bugs = bugService.getBugsByStatus(status);
            } else {
                bugs = bugService.getAllBugs();
            }

            // severity filter (in-memory)
            if (severity != null && !severity.isEmpty() && !severity.equals("All")) {
                final String sev = severity;
                bugs = bugs.stream().filter(b -> sev.equals(b.getSeverity())).collect(Collectors.toList());
            }

            writeJson(response, bugs);

        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }

        try {
            String body    = readRequestBody(request);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            int    projectId   = json.has("projectId")   ? json.get("projectId").getAsInt()     : 0;
            String title       = json.has("title")       ? json.get("title").getAsString()       : null;
            String description = json.has("description") ? json.get("description").getAsString() : null;
            String severity    = json.has("severity")    ? json.get("severity").getAsString()    : null;
            String priority    = json.has("priority")    ? json.get("priority").getAsString()    : null;

            if (title == null || title.trim().isEmpty() ||
                description == null || description.trim().isEmpty()) {
                sendJsonError(response, 400, "Title and description are required");
                return;
            }
            if (severity == null || priority == null) {
                sendJsonError(response, 400, "Severity and priority are required");
                return;
            }

            int bugId = bugService.reportBug(title.trim(), description.trim(),
                                             severity, priority, projectId, user.getUserId());
            if (bugId > 0) {
                // Log activity
                logActivity(bugId, user.getUserId(), "Bug created by " + user.getName());
                JsonObject result = new JsonObject();
                result.addProperty("success", true);
                result.addProperty("bugId", bugId);
                writeJson(response, result);
            } else {
                sendJsonError(response, 400, "Failed to report bug. Check all fields are valid.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            sendJsonError(response, 400, "Bug ID required in path"); return;
        }

        try {
            int        bugId = Integer.parseInt(pathInfo.replaceFirst("^/", ""));
            String     body  = readRequestBody(request);
            JsonObject json  = gson.fromJson(body, JsonObject.class);
            String     action = json.has("action") ? json.get("action").getAsString() : "";

            switch (action) {
                case "updateStatus": {
                    String newStatus = json.has("status") ? json.get("status").getAsString() : null;
                    if (newStatus == null) { sendJsonError(response, 400, "status is required"); return; }
                    String error = bugService.changeBugStatus(bugId, newStatus, user.getUserId(), user.getRole());
                    if (error != null) { sendJsonError(response, 400, error); return; }
                    logActivity(bugId, user.getUserId(), "Status changed to " + newStatus + " by " + user.getName());
                    sendJsonSuccess(response, "Status updated to " + newStatus, null);
                    break;
                }
                case "assign": {
                    if (!isAdmin(user)) { sendJsonError(response, 403, "Only admins can assign bugs"); return; }
                    int devId = json.has("assignedTo") ? json.get("assignedTo").getAsInt() : 0;
                    if (devId == 0) { sendJsonError(response, 400, "assignedTo is required"); return; }
                    if (bugService.assignBug(bugId, devId, user.getUserId())) {
                        logActivity(bugId, user.getUserId(), "Bug assigned by " + user.getName());
                        sendJsonSuccess(response, "Bug assigned", null);
                    } else { sendJsonError(response, 500, "Assignment failed"); }
                    break;
                }
                case "unassign": {
                    if (!isAdmin(user)) { sendJsonError(response, 403, "Only admins can unassign bugs"); return; }
                    if (bugService.unassignBug(bugId, user.getUserId())) {
                        logActivity(bugId, user.getUserId(), "Bug unassigned by " + user.getName());
                        sendJsonSuccess(response, "Bug unassigned", null);
                    } else { sendJsonError(response, 500, "Unassign failed"); }
                    break;
                }
                case "update": {
                    String title       = json.has("title")       ? json.get("title").getAsString()       : null;
                    String description = json.has("description") ? json.get("description").getAsString() : null;
                    String severity    = json.has("severity")    ? json.get("severity").getAsString()    : null;
                    String priority    = json.has("priority")    ? json.get("priority").getAsString()    : null;
                    if (bugService.updateBugDetails(bugId, title, description, severity, priority, user.getUserId())) {
                        logActivity(bugId, user.getUserId(), "Bug details updated by " + user.getName());
                        sendJsonSuccess(response, "Bug updated", null);
                    } else { sendJsonError(response, 400, "Update failed. Verify all fields."); }
                    break;
                }
                default:
                    sendJsonError(response, 400, "Unknown action: " + action);
            }
        } catch (NumberFormatException e) {
            sendJsonError(response, 400, "Invalid bug ID");
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }
        if (!isAdmin(user)) { sendJsonError(response, 403, "Only admins can delete bugs"); return; }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            sendJsonError(response, 400, "Bug ID required"); return;
        }
        try {
            int bugId = Integer.parseInt(pathInfo.replaceFirst("^/", ""));
            if (bugService.deleteBug(bugId, user.getUserId())) {
                sendJsonSuccess(response, "Bug deleted", null);
            } else { sendJsonError(response, 404, "Bug not found"); }
        } catch (NumberFormatException e) {
            sendJsonError(response, 400, "Invalid bug ID");
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Server error: " + e.getMessage());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void writeJson(HttpServletResponse response, Object obj) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(obj));
    }

    private void logActivity(int bugId, int userId, String action) {
        try {
            ActivityLog log = new ActivityLog();
            log.setBugId(bugId);
            log.setUserId(userId);
            log.setAction(action);
            log.setCreatedAt(LocalDateTime.now());
            activityLogDAO.addLog(log);
        } catch (Exception ignored) {}
    }
}
