package com.issueflow.servlet;

import com.issueflow.model.User;
import com.issueflow.service.AuthService;
import com.issueflow.service.UserService;
import com.issueflow.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/users/*")
public class UserServlet extends BaseServlet {

    private final UserService userService = new UserService();
    private final AuthService authService = new AuthService();

    // GET /api/users       → list all (Admin only)
    // GET /api/users/{id}  → single user
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null) { sendError(resp, 401, "Unauthorized"); return; }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            // Only admin can list all users; developers/testers get just dev list
            String role = req.getParameter("role");
            List<User> users = (role != null && !role.isEmpty())
                    ? userService.getUsersByRole(role)
                    : userService.getAllUsers();
            List<Map<String,Object>> safe = new ArrayList<>();
            for (User u : users) safe.add(safeUser(u));
            sendJson(resp, 200, JsonUtil.toJson(safe));
        } else {
            try {
                int id = Integer.parseInt(pathInfo.substring(1));
                User u = userService.getUserById(id);
                if (u == null) { sendError(resp, 404, "User not found"); return; }
                sendJson(resp, 200, JsonUtil.toJson(safeUser(u)));
            } catch (NumberFormatException e) { sendError(resp, 400, "Invalid user ID"); }
        }
    }

    // POST /api/users → create user (Admin only)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) {
            sendError(resp, 403, "Admin access required"); return;
        }
        try {
            Map<String,String> body = parseBody(req);
            String name     = body.get("name");
            String email    = body.get("email");
            String password = body.get("password");
            String role     = body.get("role");
            if (name == null || email == null || password == null || role == null) {
                sendError(resp, 400, "name, email, password, role are required"); return;
            }
            if (authService.registerUser(name, email, password, role)) {
                sendJson(resp, 200, "{\"success\":true,\"message\":\"User created successfully\"}");
            } else {
                sendError(resp, 400, "Email already in use or registration failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(resp, 500, "Failed to create user: " + e.getMessage());
        }
    }

    // PUT /api/users/{id} → update role/name (Admin only)
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) {
            sendError(resp, 403, "Admin access required"); return;
        }
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { sendError(resp, 400, "User ID required"); return; }
        try {
            int id   = Integer.parseInt(pathInfo.substring(1));
            User user = userService.getUserById(id);
            if (user == null) { sendError(resp, 404, "User not found"); return; }
            Map<String,String> body = parseBody(req);
            if (body.containsKey("role") && body.get("role") != null) user.setRole(body.get("role"));
            if (body.containsKey("name") && body.get("name") != null) user.setName(body.get("name"));
            boolean ok = userService.updateUser(user);
            if (ok) sendJson(resp, 200, "{\"success\":true,\"message\":\"User updated\"}");
            else    sendError(resp, 500, "Failed to update user");
        } catch (NumberFormatException e) { sendError(resp, 400, "Invalid user ID"); }
    }

    // DELETE /api/users/{id} → Admin only
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = getCurrentUser(req);
        if (current == null || !isAdmin(current)) {
            sendError(resp, 403, "Admin access required"); return;
        }
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { sendError(resp, 400, "User ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            if (id == current.getUserId()) { sendError(resp, 400, "Cannot delete yourself"); return; }
            boolean ok = userService.deleteUser(id);
            if (ok) sendJson(resp, 200, "{\"success\":true,\"message\":\"User deleted\"}");
            else    sendError(resp, 500, "Failed to delete user");
        } catch (NumberFormatException e) { sendError(resp, 400, "Invalid user ID"); }
    }

    private Map<String,Object> safeUser(User u) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("userId", u.getUserId());
        m.put("name",   u.getName());
        m.put("email",  u.getEmail());
        m.put("role",   u.getRole());
        return m;
    }
}
