package com.example.smartfit.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.smartfit.model.ExerciseStat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartFit.db";
    private static final int DATABASE_VERSION = 6; // Incremented for new columns

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_FULL_NAME = "full_name";
    public static final String COLUMN_REG_DATE = "registration_date";
    public static final String COLUMN_AGE = "age";
    public static final String COLUMN_HEIGHT = "height";
    public static final String COLUMN_BODY_WEIGHT = "body_weight";
    public static final String COLUMN_GENDER = "gender";

    // Workouts table
    public static final String TABLE_WORKOUTS = "workouts";
    public static final String COLUMN_WORKOUT_ID = "id";
    public static final String COLUMN_WORKOUT_USER_ID = "user_id";
    public static final String COLUMN_EXERCISE_NAME = "exercise_name";
    public static final String COLUMN_WEIGHT = "weight";
    public static final String COLUMN_REPS = "reps";
    public static final String COLUMN_SETS = "sets";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_STATUS = "status"; // NEW: planned, in_progress, completed

    // Create users table SQL
    private static final String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT UNIQUE NOT NULL,"
            + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL,"
            + COLUMN_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_FULL_NAME + " TEXT,"
            + COLUMN_REG_DATE + " TEXT,"
            + COLUMN_AGE + " INTEGER,"
            + COLUMN_HEIGHT + " REAL,"
            + COLUMN_BODY_WEIGHT + " REAL,"
            + COLUMN_GENDER + " TEXT"
            + ")";

    // Create workouts table SQL
    private static final String CREATE_WORKOUTS_TABLE = "CREATE TABLE " + TABLE_WORKOUTS + "("
            + COLUMN_WORKOUT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_WORKOUT_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_EXERCISE_NAME + " TEXT NOT NULL,"
            + COLUMN_WEIGHT + " REAL NOT NULL,"
            + COLUMN_REPS + " INTEGER NOT NULL,"
            + COLUMN_SETS + " INTEGER NOT NULL,"
            + COLUMN_DATE + " TEXT NOT NULL,"
            + COLUMN_STATUS + " TEXT DEFAULT 'planned',"
            + "FOREIGN KEY(" + COLUMN_WORKOUT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
            + ")";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_WORKOUTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add workouts table for existing users
            db.execSQL(CREATE_WORKOUTS_TABLE);

            // Add new columns to users table if they don't exist
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_FULL_NAME + " TEXT");
            } catch (Exception e) {
                // Column might already exist
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_REG_DATE + " TEXT");
            } catch (Exception e) {
                // Column might already exist
            }
        }

        if (oldVersion < 3) {
            // Add status column to workouts table
            try {
                db.execSQL("ALTER TABLE " + TABLE_WORKOUTS + " ADD COLUMN " + COLUMN_STATUS + " TEXT DEFAULT 'planned'");
            } catch (Exception e) {
                // Column might already exist
            }
        }

        if (oldVersion < 4) {
            // Add age, height, body_weight, gender columns to users table
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_AGE + " INTEGER");
            } catch (Exception e) {}
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_HEIGHT + " REAL");
            } catch (Exception e) {}
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_BODY_WEIGHT + " REAL");
            } catch (Exception e) {}
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_GENDER + " TEXT");
            } catch (Exception e) {}
        }
    }
    public int getCompletedWorkoutsCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DBHelper.TABLE_WORKOUTS +
                        " WHERE " + DBHelper.COLUMN_WORKOUT_USER_ID + " = ? AND " +
                        DBHelper.COLUMN_STATUS + " = 'completed'",
                new String[]{String.valueOf(userId)}
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public double getTotalVolume(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(CAST(" + COLUMN_WEIGHT + " AS REAL) * " +
                        "CAST(" + COLUMN_REPS + " AS REAL) * " +
                        "CAST(" + COLUMN_SETS + " AS REAL)), 0) " +
                        "FROM " + TABLE_WORKOUTS +
                        " WHERE " + COLUMN_WORKOUT_USER_ID + " = ? AND " +
                        COLUMN_STATUS + " = 'completed'",
                new String[]{String.valueOf(userId)}
        );

        double volume = 0;
        if (cursor.moveToFirst()) {
            volume = cursor.getDouble(0);
        }
        cursor.close();
        return volume;
    }


    public List<ExerciseStat> getExerciseStats(int userId) {
        List<ExerciseStat> stats = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_EXERCISE_NAME + ", COUNT(*) as count, " +
                        "COALESCE(SUM(CAST(" + COLUMN_WEIGHT + " AS REAL) * " +
                        "CAST(" + COLUMN_REPS + " AS REAL) * " +
                        "CAST(" + COLUMN_SETS + " AS REAL)), 0) as total_volume " +
                        "FROM " + TABLE_WORKOUTS +
                        " WHERE " + COLUMN_WORKOUT_USER_ID + " = ? AND " +
                        COLUMN_STATUS + " = 'completed' " +
                        "GROUP BY " + COLUMN_EXERCISE_NAME +
                        " ORDER BY total_volume DESC, count DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            int count = cursor.getInt(1);
            double volume = cursor.getDouble(2);
            stats.add(new ExerciseStat(name, count, volume));
        }
        cursor.close();
        return stats;
    }


    public String getWeeklyProgress(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Utiliser les fonctions date de SQLite pour éviter les soucis de format/locale
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DBHelper.TABLE_WORKOUTS +
                        " WHERE " + DBHelper.COLUMN_WORKOUT_USER_ID + " = ? AND " +
                        DBHelper.COLUMN_STATUS + " = 'completed' AND " +
                        "date(" + DBHelper.COLUMN_DATE + ") >= date('now','-7 day')",
                new String[]{String.valueOf(userId)}
        );

        int weeklyCount = 0;
        if (cursor.moveToFirst()) {
            weeklyCount = cursor.getInt(0);
        }
        cursor.close();

        return "This Week: " + weeklyCount + " Performed Workouts";
    }
    public int getTotalWorkoutsCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_WORKOUTS +
                        " WHERE " + COLUMN_WORKOUT_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Enable foreign key constraints
        db.execSQL("PRAGMA foreign_keys=ON;");
    }
}