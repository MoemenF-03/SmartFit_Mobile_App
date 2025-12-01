package com.example.smartfit.model;

public class ExerciseStat {
    private String exerciseName;
    private int count;
    private double totalVolume;

    public ExerciseStat(String exerciseName, int count, double totalVolume) {
        this.exerciseName = exerciseName;
        this.count = count;
        this.totalVolume = totalVolume;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public int getCount() {
        return count;
    }

    public double getTotalVolume() {
        return totalVolume;
    }
}
