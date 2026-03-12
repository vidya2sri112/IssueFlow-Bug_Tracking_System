package com.issueflow.servlet;

import com.google.gson.Gson;
import com.issueflow.util.GsonProvider;
import com.issueflow.util.GsonProvider;
import com.google.gson.JsonObject;
import com.issueflow.model.Comment;
import com.issueflow.model.User;
import com.issueflow.dao.CommentDAO;
import com.issueflow.dao.ActivityLogDAO;
import com.issueflow.model.ActivityLog;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CommentServlet – REST API for bug comments.
 *
 *   GET  /api/comments?bugId={id}   → list all comments for a bug
 *   POST /api/comments              → add a comment { bugId, commentText }
 *   DELETE /api/comments/{id}       → delete a comment (admin or author only)
 */
@WebServlet("/api/comments/*")
public class CommentServlet extends BaseServlet {
    private CommentDAO     commentDAO     = new CommentDAO();
    private ActivityLogDAO activityLogDAO = new ActivityLogDAO();
    private Gson           gson           = GsonProvider.get();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }

        String bugIdParam = request.getParameter("bugId");
        if (bugIdParam == null || bugIdParam.isEmpty()) {
            sendJsonError(response, 400, "bugId query parameter is required"); return;
        }
        try {
            int bugId = Integer.parseInt(bugIdParam);
            List<Comment> comments = commentDAO.getCommentsByBug(bugId);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(gson.toJson(comments));
        } catch (NumberFormatException e) {
            sendJsonError(response, 400, "Invalid bugId");
        } catch (Exception e) {
            sendJsonError(response, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }

        try {
            String body = readRequestBody(request);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            int    bugId       = json.has("bugId")       ? json.get("bugId").getAsInt()          : 0;
            String commentText = json.has("commentText") ? json.get("commentText").getAsString() : null;

            if (bugId == 0 || commentText == null || commentText.trim().isEmpty()) {
                sendJsonError(response, 400, "bugId and commentText are required"); return;
            }

            Comment comment = new Comment();
            comment.setBugId(bugId);
            comment.setUserId(user.getUserId());
            comment.setCommentText(commentText.trim());
            comment.setCreatedAt(LocalDateTime.now());

            int commentId = commentDAO.addComment(comment);
            if (commentId > 0) {
                // Log the activity
                ActivityLog log = new ActivityLog();
                log.setBugId(bugId);
                log.setUserId(user.getUserId());
                log.setAction("Comment added by " + user.getName());
                log.setCreatedAt(LocalDateTime.now());
                activityLogDAO.addLog(log);

                JsonObject result = new JsonObject();
                result.addProperty("commentId", commentId);
                sendJsonSuccess(response, "Comment added", result.toString());
            } else {
                sendJsonError(response, 500, "Failed to add comment");
            }
        } catch (Exception e) {
            sendJsonError(response, 500, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) { sendJsonError(response, 401, "Unauthorized"); return; }
        if (!isAdmin(user)) { sendJsonError(response, 403, "Only admins can delete comments"); return; }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            sendJsonError(response, 400, "Comment ID required"); return;
        }
        try {
            int commentId = Integer.parseInt(pathInfo.replaceFirst("^/", ""));
            if (commentDAO.deleteComment(commentId)) {
                sendJsonSuccess(response, "Comment deleted", null);
            } else {
                sendJsonError(response, 404, "Comment not found");
            }
        } catch (NumberFormatException e) {
            sendJsonError(response, 400, "Invalid comment ID");
        } catch (Exception e) {
            sendJsonError(response, 500, e.getMessage());
        }
    }
}
