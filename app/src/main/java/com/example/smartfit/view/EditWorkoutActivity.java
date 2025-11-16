package com.example.smartfit.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.R;
import com.example.smartfit.controller.WorkoutController;
import com.example.smartfit.model.Workout;

public class EditWorkoutActivity extends AppCompatActivity {

    private EditText etExerciseName, etWeight, etReps, etSets;
    private Button btnUpdate, btnCancel;
    private WorkoutController workoutController;
    private Workout workout;
    private int workoutId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_workout);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Workout");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        workoutController = new WorkoutController(this);

        // Get workout ID from intent
        workoutId = getIntent().getIntExtra("WORKOUT_ID", -1);
        if (workoutId == -1) {
            Toast.makeText(this, "Error loading workout", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        etExerciseName = findViewById(R.id.et_exercise_name);
        etWeight = findViewById(R.id.et_weight);
        etReps = findViewById(R.id.et_reps);
        etSets = findViewById(R.id.et_sets);
        btnUpdate = findViewById(R.id.btn_update);
        btnCancel = findViewById(R.id.btn_cancel);

        // Load workout data
        loadWorkoutData();

        btnUpdate.setOnClickListener(v -> updateWorkout());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadWorkoutData() {
        workout = workoutController.getWorkout(workoutId);
        if (workout != null) {
            etExerciseName.setText(workout.getExerciseName());
            etWeight.setText(String.valueOf(workout.getWeight()));
            etReps.setText(String.valueOf(workout.getReps()));
            etSets.setText(String.valueOf(workout.getSets()));
        } else {
            Toast.makeText(this, "Workout not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateWorkout() {
        String exerciseName = etExerciseName.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String repsStr = etReps.getText().toString().trim();
        String setsStr = etSets.getText().toString().trim();

        // Validation
        if (exerciseName.isEmpty()) {
            etExerciseName.setError("Exercise name is required");
            return;
        }
        if (weightStr.isEmpty()) {
            etWeight.setError("Weight is required");
            return;
        }
        if (repsStr.isEmpty()) {
            etReps.setError("Reps is required");
            return;
        }
        if (setsStr.isEmpty()) {
            etSets.setError("Sets is required");
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            int reps = Integer.parseInt(repsStr);
            int sets = Integer.parseInt(setsStr);

            if (weight <= 0 || reps <= 0 || sets <= 0) {
                Toast.makeText(this, "All values must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update workout object
            workout.setExerciseName(exerciseName);
            workout.setWeight(weight);
            workout.setReps(reps);
            workout.setSets(sets);

            // Update in database
            boolean success = workoutController.updateWorkout(workout);

            if (success) {
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update workout", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}