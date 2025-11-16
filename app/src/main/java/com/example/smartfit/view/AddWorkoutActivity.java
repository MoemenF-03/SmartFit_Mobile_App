package com.example.smartfit.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.R;
import com.example.smartfit.controller.WorkoutController;
import com.example.smartfit.model.Workout;
import com.example.smartfit.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddWorkoutActivity extends AppCompatActivity {

    private EditText etExerciseName, etWeight, etReps, etSets;
    private Button btnSave, btnCancel;
    private WorkoutController workoutController;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_workout);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Workout");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        workoutController = new WorkoutController(this);
        sessionManager = new SessionManager(this);

        // Initialize views
        etExerciseName = findViewById(R.id.et_exercise_name);
        etWeight = findViewById(R.id.et_weight);
        etReps = findViewById(R.id.et_reps);
        etSets = findViewById(R.id.et_sets);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);

        btnSave.setOnClickListener(v -> saveWorkout());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveWorkout() {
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

            // Get current date
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Create workout
            int userId = sessionManager.getUserId();
            Workout workout = new Workout(userId, exerciseName, weight, reps, sets, currentDate);

            // Save to database
            long result = workoutController.addWorkout(workout);

            if (result > 0) {
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to save workout", Toast.LENGTH_SHORT).show();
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