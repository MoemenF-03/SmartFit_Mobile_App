package com.example.smartfit.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.smartfit.model.Workout;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDAO {
    private DBHelper dbHelper;

    public WorkoutDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // Create: Add new workout
    public long addWorkout(Workout workout) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBHelper.COLUMN_WORKOUT_USER_ID, workout.getUserId());
        values.put(DBHelper.COLUMN_EXERCISE_NAME, workout.getExerciseName());
        values.put(DBHelper.COLUMN_WEIGHT, workout.getWeight());
        values.put(DBHelper.COLUMN_REPS, workout.getReps());
        values.put(DBHelper.COLUMN_SETS, workout.getSets());
        values.put(DBHelper.COLUMN_DATE, workout.getDate());
        values.put(DBHelper.COLUMN_STATUS, workout.getStatus() != null ? workout.getStatus() : "planned");

        long id = db.insert(DBHelper.TABLE_WORKOUTS, null, values);
        db.close();
        return id;
    }

    // Read: Get all workouts for a user
    public List<Workout> getAllWorkoutsByUserId(int userId) {
        List<Workout> workouts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DBHelper.COLUMN_WORKOUT_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(
                DBHelper.TABLE_WORKOUTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DBHelper.COLUMN_DATE + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WORKOUT_ID));
                int userIdCol = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WORKOUT_USER_ID));
                String exerciseName = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EXERCISE_NAME));
                double weight = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WEIGHT));
                int reps = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_REPS));
                int sets = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_SETS));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_DATE));

                // Get status column (with default fallback)
                String status = "planned";
                int statusIndex = cursor.getColumnIndex(DBHelper.COLUMN_STATUS);
                if (statusIndex != -1) {
                    status = cursor.getString(statusIndex);
                }

                Workout workout = new Workout(id, userIdCol, exerciseName, weight, reps, sets, date, status);
                workouts.add(workout);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return workouts;
    }

    // Read: Get single workout by ID
    public Workout getWorkoutById(int workoutId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Workout workout = null;

        String selection = DBHelper.COLUMN_WORKOUT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(workoutId)};

        Cursor cursor = db.query(
                DBHelper.TABLE_WORKOUTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WORKOUT_ID));
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WORKOUT_USER_ID));
            String exerciseName = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EXERCISE_NAME));
            double weight = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_WEIGHT));
            int reps = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_REPS));
            int sets = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_SETS));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_DATE));

            // Get status column (with default fallback)
            String status = "planned";
            int statusIndex = cursor.getColumnIndex(DBHelper.COLUMN_STATUS);
            if (statusIndex != -1) {
                status = cursor.getString(statusIndex);
            }

            workout = new Workout(id, userId, exerciseName, weight, reps, sets, date, status);
            cursor.close();
        }

        db.close();
        return workout;
    }

    // Update: Modify existing workout
    public int updateWorkout(Workout workout) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBHelper.COLUMN_EXERCISE_NAME, workout.getExerciseName());
        values.put(DBHelper.COLUMN_WEIGHT, workout.getWeight());
        values.put(DBHelper.COLUMN_REPS, workout.getReps());
        values.put(DBHelper.COLUMN_SETS, workout.getSets());
        values.put(DBHelper.COLUMN_DATE, workout.getDate());
        values.put(DBHelper.COLUMN_STATUS, workout.getStatus());

        String whereClause = DBHelper.COLUMN_WORKOUT_ID + " = ?";
        String[] whereArgs = {String.valueOf(workout.getId())};

        int rowsAffected = db.update(DBHelper.TABLE_WORKOUTS, values, whereClause, whereArgs);
        db.close();
        return rowsAffected;
    }

    // Delete: Remove workout
    public int deleteWorkout(int workoutId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String whereClause = DBHelper.COLUMN_WORKOUT_ID + " = ?";
        String[] whereArgs = {String.valueOf(workoutId)};

        int rowsDeleted = db.delete(DBHelper.TABLE_WORKOUTS, whereClause, whereArgs);
        db.close();
        return rowsDeleted;
    }

    // Get total workouts count for user
    public int getTotalWorkoutsCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + DBHelper.TABLE_WORKOUTS +
                " WHERE " + DBHelper.COLUMN_WORKOUT_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get total volume for user
    public double getTotalVolume(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT SUM(" + DBHelper.COLUMN_WEIGHT + " * " +
                DBHelper.COLUMN_REPS + " * " + DBHelper.COLUMN_SETS + ") FROM " +
                DBHelper.TABLE_WORKOUTS + " WHERE " + DBHelper.COLUMN_WORKOUT_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        double totalVolume = 0;
        if (cursor.moveToFirst()) {
            totalVolume = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return totalVolume;
    }

}