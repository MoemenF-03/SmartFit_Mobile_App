package com.example.smartfit.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * UTILS - Session Manager
 * Manages user login sessions using SharedPreferences
 */
public class SessionManager {
    private static final String PREF_NAME = "SmartFitSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "fullName";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Create login session
     */
    public void createLoginSession(int userId, String username, String email, String fullName) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.apply();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get logged in user ID
     */
    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get username
     */
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    /**
     * Get email
     */
    public String getEmail() {
        return prefs.getString(KEY_EMAIL, null);
    }

    /**
     * Get full name
     */
    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, null);
    }

    /**
     * Logout user - clear all session data
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }


    // =========================
    // FITNESS DATA EXTENSION
    // =========================

    public void saveFitnessData(String age, String weight, String height, String gender) {
        editor.putString("user_age", age);
        editor.putString("user_weight", weight);
        editor.putString("user_height", height);
        editor.putString("user_gender", gender);
        editor.apply();
    }

    public String getUserAge() {
        return prefs.getString("user_age", null);
    }

    public String getUserWeight() {
        return prefs.getString("user_weight", null);
    }

    public String getUserHeight() {
        return prefs.getString("user_height", null);
    }

    public String getUserGender() {
        return prefs.getString("user_gender", null);
    }

    public void updateWeight(String weight) {
        editor.putString("user_weight", weight);
        editor.apply();
    }

    public void updateHeight(String height) {
        editor.putString("user_height", height);
        editor.apply();
    }
}
