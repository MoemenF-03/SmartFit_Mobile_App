package com.example.smartfit.model;

public class Workout {
    private int id;
    private int userId;
    private String exerciseName;
    private double weight;
    private int reps;
    private int sets;
    private String date;
    private String status; // "planned", "in_progress", "completed"

    // Constructor for new workout (without id)
    public Workout(int userId, String exerciseName, double weight, int reps, int sets, String date) {
        this.userId = userId;
        this.exerciseName = exerciseName;
        this.weight = weight;
        this.reps = reps;
        this.sets = sets;
        this.date = date;
        this.status = "planned"; // Default status
    }

    // Constructor for existing workout (with id)
    public Workout(int id, int userId, String exerciseName, double weight, int reps, int sets, String date, String status) {
        this.id = id;
        this.userId = userId;
        this.exerciseName = exerciseName;
        this.weight = weight;
        this.reps = reps;
        this.sets = sets;
        this.date = date;
        this.status = status != null ? status : "planned";
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public double getWeight() {
        return weight;
    }

    public int getReps() {
        return reps;
    }

    public int getSets() {
        return sets;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Calculate total volume (weight × reps × sets)
    public double getTotalVolume() {
        return weight * reps * sets;
    }

    @Override
    public String toString() {
        return "Workout{" +
                "id=" + id +
                ", exerciseName='" + exerciseName + '\'' +
                ", weight=" + weight +
                ", reps=" + reps +
                ", sets=" + sets +
                ", date='" + date + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}