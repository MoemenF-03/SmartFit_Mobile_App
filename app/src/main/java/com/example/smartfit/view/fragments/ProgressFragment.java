package com.example.smartfit.view.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartfit.R;
import com.example.smartfit.adapter.ExerciseStatAdapter;
import com.example.smartfit.database.DBHelper;
import com.example.smartfit.model.ExerciseStat;
import com.example.smartfit.utils.SessionManager;

import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private TextView tvTotalWorkouts;
    private TextView tvTotalVolume;
    private TextView tvWeeklyProgress;
    private RecyclerView rvExerciseStats;
    private ExerciseStatAdapter adapter;
    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private int userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        // Initialize views
        tvTotalWorkouts = view.findViewById(R.id.tvTotalWorkouts);
        tvTotalVolume = view.findViewById(R.id.tvTotalVolume);
        tvWeeklyProgress = view.findViewById(R.id.tvWeeklyProgress);
        rvExerciseStats = view.findViewById(R.id.rvExerciseStats);

        // Setup RecyclerView
        rvExerciseStats.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExerciseStatAdapter(new java.util.ArrayList<>());
        rvExerciseStats.setAdapter(adapter);

        // Initialize database helper
        dbHelper = new DBHelper(getContext());
        sessionManager = new SessionManager(requireContext());
        userId = sessionManager.getUserId();

        // Load statistics
        loadStatistics();

        return view;
    }

    private void loadStatistics() {
        if (userId <= 0) {
            tvTotalWorkouts.setText("0");
            tvTotalVolume.setText("0 kg");
            tvWeeklyProgress.setText("Reconnect");
            adapter.updateStats(new java.util.ArrayList<>());
            return;
        }

        try {
            // Total workouts completed
            int completedWorkouts = dbHelper.getCompletedWorkoutsCount(userId);
            tvTotalWorkouts.setText(String.valueOf(completedWorkouts));

            // Total volume (only completed workouts)
            double totalVolume = dbHelper.getTotalVolume(userId);
            tvTotalVolume.setText(String.format(Locale.getDefault(), "%.0f kg", totalVolume));

            // Exercise statistics (only completed workouts)
            List<ExerciseStat> stats = dbHelper.getExerciseStats(userId);

            adapter.updateStats(stats);
            if (stats == null || stats.isEmpty()) {
                tvWeeklyProgress.setText("No workouts yet");
            } else {
                tvWeeklyProgress.setText(dbHelper.getWeeklyProgress(userId));
            }
        } catch (Exception e) {
            tvTotalWorkouts.setText("0");
            tvTotalVolume.setText("0 kg");
            tvWeeklyProgress.setText("Erreur: " + e.getMessage());
            adapter.updateStats(new java.util.ArrayList<>());
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        loadStatistics(); // Refresh data when fragment becomes visible
    }
}
