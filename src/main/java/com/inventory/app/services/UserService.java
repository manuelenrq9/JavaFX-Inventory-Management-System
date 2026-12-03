package com.inventory.app.services;

import com.inventory.app.dao.UserDAO;
import com.inventory.app.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user after validation and hashing the password.
     */
    public void registerUser(String name, String username, String rawPassword, String email) {
        validateInput(name, username, rawPassword, email);

        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        String hashedPassword = hashPassword(rawPassword);
        User newUser = new User(name.trim(), username.trim(), hashedPassword, email.trim());
        userDAO.save(newUser);
    }

    /**
     * Authenticates a user login attempt. Returns the User object if successful, or null/throws if invalid.
     */
    public User login(String username, String rawPassword) {
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        String hashedInputPassword = hashPassword(rawPassword);
        if (!user.getPassword().equals(hashedInputPassword)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        return user;
    }

    /**
     * Utility method to hash passwords securely using SHA-256.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Input validation rules for registration.
     */
    private void validateInput(String name, String username, String password, String email) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (username == null || username.trim().isEmpty() || username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters long.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }
}