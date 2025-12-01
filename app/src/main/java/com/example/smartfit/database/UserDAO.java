package com.example.smartfit.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.smartfit.model.User;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * DATABASE - User Data Access Object
 * Handles all user-related database operations
 */
public class UserDAO {
    private DBHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = new DBHelper(context);
    }


    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBHelper.COLUMN_USERNAME, user.getUsername());
        values.put(DBHelper.COLUMN_EMAIL, user.getEmail());
        values.put(DBHelper.COLUMN_AGE, user.getAge());
        values.put(DBHelper.COLUMN_HEIGHT, user.getHeight());
        values.put(DBHelper.COLUMN_BODY_WEIGHT, user.getBodyWeight());
        values.put(DBHelper.COLUMN_GENDER, user.getGender());
        values.put(DBHelper.COLUMN_PASSWORD, user.getPassword()); // In production, hash this!
        values.put(DBHelper.COLUMN_FULL_NAME, user.getFullName());

        // Add current date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
        values.put(DBHelper.COLUMN_REG_DATE, currentDate);

        long result = db.insert(DBHelper.TABLE_USERS, null, values);
        db.close();
        return result;
    }

    /**
     * Login user
     * @return User object if credentials are valid, null otherwise
     */
    public User loginUser(String usernameOrEmail, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String query = "SELECT * FROM " + DBHelper.TABLE_USERS +
                " WHERE (" + DBHelper.COLUMN_USERNAME + " = ? OR " +
                DBHelper.COLUMN_EMAIL + " = ?) AND " +
                DBHelper.COLUMN_PASSWORD + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{usernameOrEmail, usernameOrEmail, password});

        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_PASSWORD)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FULL_NAME)));
            user.setRegistrationDate(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_REG_DATE)));
            user.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_AGE)));
            user.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_HEIGHT)));
            user.setBodyWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_BODY_WEIGHT)));
            user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_GENDER)));
        }

        cursor.close();
        db.close();
        return user;
    }

    /**
     * Check if username already exists
     */
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT 1 FROM " + DBHelper.TABLE_USERS +
                " WHERE " + DBHelper.COLUMN_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    /**
     * Check if email already exists
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT 1 FROM " + DBHelper.TABLE_USERS +
                " WHERE " + DBHelper.COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        Cursor cursor = db.query(
                DBHelper.TABLE_USERS,
                null,
                DBHelper.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FULL_NAME)));
            user.setRegistrationDate(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_REG_DATE)));

            // optional fields
            try {
                user.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_AGE)));
            } catch (Exception ignored) {}
            try {
                user.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_HEIGHT)));
            } catch (Exception ignored) {}
            try {
                user.setBodyWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_BODY_WEIGHT)));
            } catch (Exception ignored) {}
            try {
                user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_GENDER)));
            } catch (Exception ignored) {}
        }

        cursor.close();
        db.close();
        return user;
    }

    /**
     * Get user by username
     */
    public User getUserByUsername(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String query = "SELECT * FROM " + DBHelper.TABLE_USERS +
                " WHERE " + DBHelper.COLUMN_USERNAME + " = ? LIMIT 1";

        Cursor cursor = db.rawQuery(query, new String[]{username});

        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_PASSWORD)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FULL_NAME)));
            user.setRegistrationDate(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_REG_DATE)));
            // optional fields
            try {
                user.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_AGE)));
            } catch (Exception ignored) {}
            try {
                user.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_HEIGHT)));
            } catch (Exception ignored) {}
            try {
                user.setBodyWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_BODY_WEIGHT)));
            } catch (Exception ignored) {}
            try {
                user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_GENDER)));
            } catch (Exception ignored) {}
        }

        cursor.close();
        db.close();
        return user;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COLUMN_FULL_NAME, user.getFullName());
        values.put(DBHelper.COLUMN_AGE, user.getAge());
        values.put(DBHelper.COLUMN_HEIGHT, user.getHeight());
        values.put(DBHelper.COLUMN_BODY_WEIGHT, user.getBodyWeight());
        values.put(DBHelper.COLUMN_GENDER, user.getGender());
        values.put(DBHelper.COLUMN_EMAIL, user.getEmail()); // optional
        // don't update password here unless needed

        int rows = db.update(DBHelper.TABLE_USERS, values,
                DBHelper.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(user.getId())});
        db.close();
        return rows > 0;
    }

}