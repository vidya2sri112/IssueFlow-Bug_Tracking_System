package com.issueflow.servlet;

import com.issueflow.model.User;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

/**
 * BaseServlet – Shared helpers for all IssueFlow servlets.
 * Provides both the simple sendJson/sendError/parseBody API (used by UserServlet/ProjectServlet)
 * and the sendJsonSuccess/sendJsonError/readRequestBody/session API (used by AuthServlet/BugServlet).
 */
public abstract class BaseServlet extends HttpServlet {

    // -----------------------------------------------------------------------
    // Low-level JSON response helpers
    // -----------------------------------------------------------------------

    protected void sendJson(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(json);
    }

    protected void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        sendJson(resp, status, "{\"error\":\"" + escape(message) + "\"}");
    }

    // -----------------------------------------------------------------------
    // Higher-level success / error helpers (used by AuthServlet & BugServlet)
    // -----------------------------------------------------------------------

    protected void sendJsonError(HttpServletResponse response, int statusCode, String message) throws IOException {
        sendError(response, statusCode, message);
    }

    protected void sendJsonSuccess(HttpServletResponse response, String message, Object data) throws IOException {
        String dataJson;
        if (data == null) {
            dataJson = "null";
        } else if (data instanceof String) {
            String s = ((String) data).trim();
            if (s.startsWith("{") || s.startsWith("[")) {
                dataJson = s;
            } else {
                dataJson = "\"" + escape(s) + "\"";
            }
        } else {
            dataJson = data.toString();
        }
        String json = "{\"success\":true,\"message\":\"" + escape(message) + "\",\"data\":" + dataJson + "}";
        sendJson(response, 200, json);
    }

    // -----------------------------------------------------------------------
    // Request body helpers
    // -----------------------------------------------------------------------

    protected String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    protected Map<String, String> parseBody(HttpServletRequest req) throws IOException {
        String raw = readRequestBody(req);
        return parseSimpleJson(raw);
    }

    private Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.isEmpty()) return map;
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}"))   json = json.substring(0, json.length() - 1);
        for (String pair : json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) {
                String k = kv[0].trim().replaceAll("^\"|\"$", "");
                String v = kv[1].trim().replaceAll("^\"|\"$", "");
                map.put(k, v);
            }
        }
        return map;
    }

    // -----------------------------------------------------------------------
    // Session / user helpers
    // -----------------------------------------------------------------------

    protected User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("user");
        }
        return null;
    }

    protected void setCurrentUser(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);
    }

    protected void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    // -----------------------------------------------------------------------
    // Role helpers
    // -----------------------------------------------------------------------

    protected boolean isAdmin(User user) {
        return user != null && "Admin".equals(user.getRole());
    }

    protected boolean isDeveloper(User user) {
        return user != null && "Developer".equals(user.getRole());
    }

    protected boolean isTester(User user) {
        return user != null && "Tester".equals(user.getRole());
    }

    protected boolean isAuthorized(User user, String requiredRole) {
        return user != null && requiredRole.equals(user.getRole());
    }

    // -----------------------------------------------------------------------
    // Internal utility
    // -----------------------------------------------------------------------

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
