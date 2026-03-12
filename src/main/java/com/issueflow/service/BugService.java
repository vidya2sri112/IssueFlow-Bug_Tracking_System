package com.issueflow.service;

import com.issueflow.dao.ActivityLogDAO;
import com.issueflow.dao.BugDAO;
import com.issueflow.model.ActivityLog;
import com.issueflow.model.Bug;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BugService – Business logic for bug lifecycle, workflow rules, and validation.
 *
 * Workflow Rules:
 *   Open        → Developer: [In Progress]         Admin: [In Progress, Resolved, Closed]
 *   In Progress → Developer: [Resolved]             Admin: [Resolved, Closed, Open]
 *   Resolved    → Tester:    [Closed, Open]         Admin: [Closed, Open]
 *   Closed      → Admin:     [Open]
 */
public class BugService {

    private final BugDAO         bugDAO         = new BugDAO();
    private final ActivityLogDAO activityLogDAO = new ActivityLogDAO();

    // ── Workflow transition table ────────────────────────────────────────────
    private static final Map<String, Map<String, List<String>>> TRANSITIONS;
    static {
        Map<String, Map<String, List<String>>> t = new HashMap<>();

        Map<String, List<String>> fromOpen = new HashMap<>();
        fromOpen.put("Developer", Arrays.asList("In Progress"));
        fromOpen.put("Admin",     Arrays.asList("In Progress", "Resolved", "Closed"));
        t.put("Open", fromOpen);

        Map<String, List<String>> fromInProgress = new HashMap<>();
        fromInProgress.put("Developer", Arrays.asList("Resolved"));
        fromInProgress.put("Admin",     Arrays.asList("Resolved", "Closed", "Open"));
        t.put("In Progress", fromInProgress);

        Map<String, List<String>> fromResolved = new HashMap<>();
        fromResolved.put("Tester", Arrays.asList("Closed", "Open"));
        fromResolved.put("Admin",  Arrays.asList("Closed", "Open"));
        t.put("Resolved", fromResolved);

        Map<String, List<String>> fromClosed = new HashMap<>();
        fromClosed.put("Admin", Arrays.asList("Open"));
        t.put("Closed", fromClosed);

        TRANSITIONS = Collections.unmodifiableMap(t);
    }

    // ── Read ─────────────────────────────────────────────────────────────────

    public Bug getBugById(int bugId)                { return bugDAO.getBugById(bugId); }
    public Bug getBugByCode(String code)            { return bugDAO.getBugByCode(code); }
    public List<Bug> getAllBugs()                   { return bugDAO.getAllBugs(); }
    public List<Bug> getBugsByProject(int pid)      { return bugDAO.getBugsByProject(pid); }
    public List<Bug> getBugsByStatus(String status) { return bugDAO.getBugsByStatus(status); }
    public List<Bug> getBugsByAssignee(int uid)     { return bugDAO.getBugsByAssignee(uid); }
    public List<Bug> getBugsByReporter(int uid)     { return bugDAO.getBugsByReporter(uid); }

    public List<Bug> searchBugs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllBugs();
        return bugDAO.searchBugs(keyword.trim());
    }

    // ── Create ───────────────────────────────────────────────────────────────

    /**
     * Reports a new bug (status always starts as Open).
     * Returns the generated bugId, or -1 on validation/DB failure.
     */
    public int reportBug(String title, String description, String severity,
                         String priority, int projectId, int reportedBy) {
        if (!isValidBugInput(title, description, severity, priority)) return -1;

        Bug bug = new Bug();
        bug.setTitle(title.trim());
        bug.setDescription(description.trim());
        bug.setSeverity(severity);
        bug.setPriority(priority);
        bug.setProjectId(projectId);
        bug.setReportedBy(reportedBy);

        int bugId = bugDAO.addBug(bug);
        if (bugId > 0) logActivity(bugId, reportedBy, "Bug created");
        return bugId;
    }

    // ── Status change (enforces workflow) ────────────────────────────────────

    /**
     * Changes bug status after validating workflow rules.
     * Returns null on success, or an error message string on failure.
     */
    public String changeBugStatus(int bugId, String newStatus, int userId, String userRole) {
        Bug bug = getBugById(bugId);
        if (bug == null) return "Bug not found.";
        if (!isValidStatus(newStatus)) return "Invalid status: " + newStatus;

        String validationError = validateTransition(bug.getStatus(), newStatus, userRole);
        if (validationError != null) return validationError;

        if (!bugDAO.updateBugStatus(bugId, newStatus)) return "Database error updating status.";
        logActivity(bugId, userId, "Status changed to " + newStatus);
        return null; // success
    }

    // ── Assignment ───────────────────────────────────────────────────────────

    public boolean assignBug(int bugId, int developerId, int assignedByUserId) {
        if (!bugDAO.assignBugToUser(bugId, developerId)) return false;
        logActivity(bugId, assignedByUserId, "Bug assigned to developer (id=" + developerId + ")");
        return true;
    }

    public boolean unassignBug(int bugId, int unassignedByUserId) {
        if (!bugDAO.unassignBug(bugId)) return false;
        logActivity(bugId, unassignedByUserId, "Bug assignment removed");
        return true;
    }

    // ── Update / Delete ──────────────────────────────────────────────────────

    public boolean updateBugDetails(int bugId, String title, String description,
                                    String severity, String priority, int updatedBy) {
        Bug bug = getBugById(bugId);
        if (bug == null || !isValidBugInput(title, description, severity, priority)) return false;
        bug.setTitle(title.trim());
        bug.setDescription(description.trim());
        bug.setSeverity(severity);
        bug.setPriority(priority);
        if (!bugDAO.updateBug(bug)) return false;
        logActivity(bugId, updatedBy, "Bug details updated");
        return true;
    }

    public boolean deleteBug(int bugId, int deletedBy) {
        if (!bugDAO.deleteBug(bugId)) return false;
        logActivity(bugId, deletedBy, "Bug deleted");
        return true;
    }

    // ── Workflow helpers ─────────────────────────────────────────────────────

    /**
     * Returns an error message if the transition is not allowed, null if valid.
     */
    public String validateTransition(String currentStatus, String newStatus, String role) {
        Map<String, List<String>> byRole = TRANSITIONS.get(currentStatus);
        if (byRole == null) return "Unknown current status: " + currentStatus;
        List<String> allowed = byRole.getOrDefault(role, Collections.emptyList());
        if (!allowed.contains(newStatus)) {
            return String.format("Role '%s' cannot move a bug from '%s' to '%s'.", role, currentStatus, newStatus);
        }
        return null;
    }

    public List<String> getAllowedTransitions(String currentStatus, String role) {
        Map<String, List<String>> byRole = TRANSITIONS.get(currentStatus);
        if (byRole == null) return Collections.emptyList();
        return byRole.getOrDefault(role, Collections.emptyList());
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void logActivity(int bugId, int userId, String action) {
        ActivityLog log = new ActivityLog();
        log.setBugId(bugId);
        log.setUserId(userId);
        log.setAction(action);
        log.setCreatedAt(LocalDateTime.now());
        activityLogDAO.addLog(log);
    }

    private boolean isValidBugInput(String title, String description,
                                    String severity, String priority) {
        return title     != null && !title.trim().isEmpty()       &&
               description != null && !description.trim().isEmpty() &&
               isValidSeverity(severity) &&
               isValidPriority(priority);
    }

    private boolean isValidStatus(String s) {
        return s != null && (s.equals("Open") || s.equals("In Progress")
                          || s.equals("Resolved") || s.equals("Closed"));
    }

    private boolean isValidSeverity(String s) {
        return s != null && (s.equals("Low") || s.equals("Medium")
                          || s.equals("High") || s.equals("Critical"));
    }

    private boolean isValidPriority(String p) {
        return p != null && (p.equals("P1") || p.equals("P2") || p.equals("P3"));
    }
}
