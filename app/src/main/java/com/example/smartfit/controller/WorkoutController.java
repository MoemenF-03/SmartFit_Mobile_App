package com.example.smartfit.controller;

import android.content.Context;
import com.example.smartfit.database.WorkoutDAO;
import com.example.smartfit.model.Workout;
import java.util.List;

public class WorkoutController {
    private WorkoutDAO workoutDAO;

    public WorkoutController(Context context) {
        this.workoutDAO = new WorkoutDAO(context);
    }

    // Add new workout
    public long addWorkout(Workout workout) {
        return workoutDAO.addWorkout(workout);
    }

    // Get all workouts for a user
    public List<Workout> getUserWorkouts(int userId) {
        return workoutDAO.getAllWorkoutsByUserId(userId);
    }

    // Get single workout
    public Workout getWorkout(int workoutId) {
        return workoutDAO.getWorkoutById(workoutId);
    }

    // Update workout
    public boolean updateWorkout(Workout workout) {
        return workoutDAO.updateWorkout(workout) > 0;
    }

    // Delete workout
    public boolean deleteWorkout(int workoutId) {
        return workoutDAO.deleteWorkout(workoutId) > 0;
    }

    // Get statistics
    public int getTotalWorkouts(int userId) {
        return workoutDAO.getTotalWorkoutsCount(userId);
    }

    public double getTotalVolume(int userId) {
        return workoutDAO.getTotalVolume(userId);
    }
}