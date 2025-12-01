package com.example.smartfit.view.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartfit.R;
import com.example.smartfit.adapter.WorkoutAdapter;
import com.example.smartfit.controller.WorkoutController;
import com.example.smartfit.model.Workout;
import com.example.smartfit.utils.SessionManager;
import com.example.smartfit.view.AddWorkoutActivity;
import com.example.smartfit.view.EditWorkoutActivity;
import com.example.smartfit.view.WorkoutTimerActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class WorkoutsFragment extends Fragment implements WorkoutAdapter.OnWorkoutClickListener {

    private RecyclerView recyclerView;
    private WorkoutAdapter adapter;
    private FloatingActionButton fabAddWorkout;
    private TextView tvEmptyMessage;
    private WorkoutController workoutController;
    private SessionManager sessionManager;
    private List<Workout> workoutList;

    // Activity Result Launcher for Add Workout
    private ActivityResultLauncher<Intent> addWorkoutLauncher;
    // Activity Result Launcher for Edit Workout
    private ActivityResultLauncher<Intent> editWorkoutLauncher;
    // Activity Result Launcher for Workout Timer
    private ActivityResultLauncher<Intent> workoutTimerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register activity result launchers
        addWorkoutLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        loadWorkouts(); // Refresh list
                        Toast.makeText(requireContext(), "Workout added!", Toast.LENGTH_SHORT).show();
                    }
                });

        editWorkoutLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        loadWorkouts(); // Refresh list
                        Toast.makeText(requireContext(), "Workout updated!", Toast.LENGTH_SHORT).show();
                    }
                });

        workoutTimerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        loadWorkouts(); // Refresh list to show completed status
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_workouts, container, false);

        workoutController = new WorkoutController(requireContext());
        sessionManager = new SessionManager(requireContext());

        recyclerView = view.findViewById(R.id.recycler_view_workouts);
        fabAddWorkout = view.findViewById(R.id.fab_add_workout);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);

        // Setup RecyclerView
        workoutList = new ArrayList<>();
        adapter = new WorkoutAdapter(workoutList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Load workouts
        loadWorkouts();

        // FAB click listener
        fabAddWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddWorkoutActivity.class);
            addWorkoutLauncher.launch(intent);
        });

        return view;
    }

    private void loadWorkouts() {
        int userId = sessionManager.getUserId();
        workoutList = workoutController.getUserWorkouts(userId);
        adapter.updateWorkouts(workoutList);

        // Show/hide empty message
        if (workoutList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onWorkoutClick(Workout workout) {
        // Open edit activity
        Intent intent = new Intent(requireContext(), EditWorkoutActivity.class);
        intent.putExtra("WORKOUT_ID", workout.getId());
        editWorkoutLauncher.launch(intent);
    }

    @Override
    public void onWorkoutLongClick(Workout workout) {
        // Show delete confirmation dialog
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Workout")
                .setMessage("Are you sure you want to delete this workout?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = workoutController.deleteWorkout(workout.getId());
                    if (deleted) {
                        loadWorkouts();
                        Toast.makeText(requireContext(), "Workout deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Failed to delete workout", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStartWorkout(Workout workout) {
        if (!"in_progress".equals(workout.getStatus()) && !"completed".equals(workout.getStatus())) {
            workout.setStatus("in_progress");
            workoutController.updateWorkout(workout);
        }
        Intent intent = new Intent(requireContext(), WorkoutTimerActivity.class);
        intent.putExtra("WORKOUT_ID", workout.getId());
        workoutTimerLauncher.launch(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWorkouts(); // Refresh when returning to fragment
    }
}