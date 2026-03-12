package com.issueflow.servlet;

import com.google.gson.Gson;
import com.issueflow.util.GsonProvider;
import com.google.gson.JsonObject;
import com.issueflow.model.User;
import com.issueflow.service.AuthService;
import com.issueflow.service.UserService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/auth/*")
public class AuthServlet extends BaseServlet {
    private AuthService authService = new AuthService();
    private UserService userService = new UserService();
    private Gson gson = GsonProvider.get();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/login".equals(pathInfo)) {
            handleLogin(request, response);
        } else if ("/logout".equals(pathInfo)) {
            handleLogout(request, response);
        } else if ("/register".equals(pathInfo)) {
            handleRegister(request, response);
        } else if ("/change-password".equals(pathInfo)) {
            handleChangePassword(request, response);
        } else {
            sendJsonError(response, 404, "Endpoint not found");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/current".equals(pathInfo)) {
            handleGetCurrentUser(request, response);
        } else {
            sendJsonError(response, 404, "Endpoint not found");
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String body = readRequestBody(request);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            String email    = json.has("email")    ? json.get("email").getAsString()    : null;
            String password = json.has("password") ? json.get("password").getAsString() : null;

            if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
                sendJsonError(response, 400, "Email and password are required");
                return;
            }

            User user = authService.authenticate(email, password);
            if (user != null) {
                setCurrentUser(request, user);
                // Return user object under "user" key so JS can do: data.user
                String userJson = buildUserJson(user);
                // Inline JSON so it parses as object, not string
                String responseJson = "{\"success\":true,\"message\":\"Login successful\",\"user\":" + userJson + "}";
                sendJson(response, 200, responseJson);
            } else {
                sendJsonError(response, 401, "Invalid email or password");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Login failed: " + e.getMessage());
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logout(request);
        sendJson(response, 200, "{\"success\":true,\"message\":\"Logout successful\"}");
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = getCurrentUser(request);
            if (currentUser == null || !isAdmin(currentUser)) {
                sendJsonError(response, 403, "Only admins can register users");
                return;
            }
            String body = readRequestBody(request);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            String name     = json.has("name")     ? json.get("name").getAsString()     : null;
            String email    = json.has("email")    ? json.get("email").getAsString()    : null;
            String password = json.has("password") ? json.get("password").getAsString() : null;
            String role     = json.has("role")     ? json.get("role").getAsString()     : null;

            if (name == null || email == null || password == null || role == null) {
                sendJsonError(response, 400, "All fields are required");
                return;
            }
            if (authService.registerUser(name, email, password, role)) {
                sendJson(response, 200, "{\"success\":true,\"message\":\"User registered successfully\"}");
            } else {
                sendJsonError(response, 400, "Registration failed – email may already be in use");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Registration failed: " + e.getMessage());
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = getCurrentUser(request);
            if (currentUser == null) { sendJsonError(response, 401, "Unauthorized"); return; }
            String body = readRequestBody(request);
            JsonObject json = gson.fromJson(body, JsonObject.class);
            String oldPassword = json.has("oldPassword") ? json.get("oldPassword").getAsString() : null;
            String newPassword = json.has("newPassword") ? json.get("newPassword").getAsString() : null;
            if (oldPassword == null || newPassword == null) {
                sendJsonError(response, 400, "Old and new passwords are required"); return;
            }
            if (authService.changePassword(currentUser.getUserId(), oldPassword, newPassword)) {
                sendJson(response, 200, "{\"success\":true,\"message\":\"Password changed successfully\"}");
            } else {
                sendJsonError(response, 400, "Old password is incorrect");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonError(response, 500, "Password change failed: " + e.getMessage());
        }
    }

    private void handleGetCurrentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getCurrentUser(request);
        if (user != null) {
            String responseJson = "{\"success\":true,\"user\":" + buildUserJson(user) + "}";
            sendJson(response, 200, responseJson);
        } else {
            sendJsonError(response, 401, "No user logged in");
        }
    }

    private String buildUserJson(User user) {
        return "{\"userId\":" + user.getUserId()
             + ",\"name\":\"" + escapeJson(user.getName())   + "\""
             + ",\"email\":\"" + escapeJson(user.getEmail())  + "\""
             + ",\"role\":\"" + escapeJson(user.getRole())   + "\"}";
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
