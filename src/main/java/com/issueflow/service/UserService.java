package com.issueflow.service;

import com.issueflow.dao.UserDAO;
import com.issueflow.model.User;
import java.util.List;

public class UserService {
    private UserDAO userDAO = new UserDAO();

    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    public User getUserByEmail(String email) {
        return userDAO.getUserByEmail(email);
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.getUsersByRole(role);
    }

    public List<User> getDevelopers() {
        return userDAO.getUsersByRole("Developer");
    }

    public List<User> getTesters() {
        return userDAO.getUsersByRole("Tester");
    }

    public List<User> getAdmins() {
        return userDAO.getUsersByRole("Admin");
    }

    public boolean updateUser(User user) {
        if (user == null || user.getUserId() <= 0) {
            return false;
        }
        return userDAO.updateUser(user);
    }

    public boolean deleteUser(int userId) {
        if (userId <= 0) {
            return false;
        }
        return userDAO.deleteUser(userId);
    }

    public boolean userExists(String email) {
        return userDAO.userExists(email);
    }
}
