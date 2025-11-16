package com.example.smartfit.controller;


import android.content.Context;
import android.text.TextUtils;
import android.util.Patterns;
import com.example.smartfit.database.UserDAO;
import com.example.smartfit.model.User;
import com.example.smartfit.utils.SessionManager;

/**
 * CONTROLLER - Authentication Controller
 * Handles all authentication logic (validation, login, register)
 */
public class AuthController {
    private Context context;
    private UserDAO userDAO;
    private SessionManager sessionManager;

    public AuthController(Context context) {
        this.context = context;
        this.userDAO = new UserDAO(context);
        this.sessionManager = new SessionManager(context);
    }

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validate password (minimum 6 characters)
     */
    public boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }

    /**
     * Validate username (3-20 characters, alphanumeric)
     */
    public boolean isValidUsername(String username) {
        if (TextUtils.isEmpty(username)) return false;
        return username.length() >= 3 && username.length() <= 20 &&
                username.matches("[a-zA-Z0-9_]+");
    }

    /**
     * Register new user
     * @return Result message
     */
    public String registerUser(String username, String email, String password,
                               String confirmPassword, String fullName) {

        // Validate all fields
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(fullName)) {
            return "All fields are required";
        }

        // Validate username
        if (!isValidUsername(username)) {
            return "Username must be 3-20 characters (letters, numbers, underscore only)";
        }

        // Validate email
        if (!isValidEmail(email)) {
            return "Invalid email format";
        }

        // Validate password
        if (!isValidPassword(password)) {
            return "Password must be at least 6 characters";
        }

        // Check password match
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match";
        }

        // Check if username exists
        if (userDAO.isUsernameExists(username)) {
            return "Username already taken";
        }

        // Check if email exists
        if (userDAO.isEmailExists(email)) {
            return "Email already registered";
        }

        // Create new user
        User user = new User(username, email, password, fullName);
        long result = userDAO.registerUser(user);

        if (result != -1) {
            return "SUCCESS";
        } else {
            return "Registration failed. Please try again";
        }
    }

    /**
     * Login user
     * @return Result message
     */
    public String loginUser(String usernameOrEmail, String password) {

        // Validate inputs
        if (TextUtils.isEmpty(usernameOrEmail) || TextUtils.isEmpty(password)) {
            return "Please enter username/email and password";
        }

        // Attempt login
        User user = userDAO.loginUser(usernameOrEmail, password);

        if (user != null) {
            // Create session
            sessionManager.createLoginSession(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getFullName()
            );
            return "SUCCESS";
        } else {
            return "Invalid credentials";
        }
    }

    /**
     * Check if user is logged in
     */
    public boolean isUserLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    /**
     * Logout user
     */
    public void logoutUser() {
        sessionManager.logout();
    }

    /**
     * Get current user ID
     */
    public int getCurrentUserId() {
        return sessionManager.getUserId();
    }
}