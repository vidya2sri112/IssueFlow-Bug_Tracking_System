package com.issueflow.service;

import com.issueflow.dao.UserDAO;
import com.issueflow.model.User;
import com.issueflow.util.PasswordUtil;

public class AuthService {
    private UserDAO userDAO = new UserDAO();

    public User authenticate(String email, String password) {
        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByEmail(email);
        if (user != null && PasswordUtil.verifyPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public boolean registerUser(String name, String email, String password, String role) {
        if (!isValidInput(name, email, password, role)) {
            return false;
        }

        if (userDAO.userExists(email)) {
            return false;
        }

        if (!PasswordUtil.isValidPassword(password)) {
            return false;
        }

        if (!PasswordUtil.isValidEmail(email)) {
            return false;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(PasswordUtil.hashPassword(password));
        user.setRole(role);

        return userDAO.addUser(user) > 0;
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            return false;
        }

        if (!PasswordUtil.verifyPassword(oldPassword, user.getPassword())) {
            return false;
        }

        if (!PasswordUtil.isValidPassword(newPassword)) {
            return false;
        }

        String hashedNewPassword = PasswordUtil.hashPassword(newPassword);
        return userDAO.updatePassword(userId, hashedNewPassword);
    }

    private boolean isValidInput(String... inputs) {
        for (String input : inputs) {
            if (input == null || input.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
