package com.example.smartfit.view;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.R;
import com.example.smartfit.controller.WorkoutController;
import com.example.smartfit.model.Workout;

public class WorkoutTimerActivity extends AppCompatActivity {

    private TextView tvExerciseName, tvCurrentSet, tvTimer, tvInstruction;
    private ProgressBar progressBar;
    private Button btnStartPause, btnNextSet, btnFinish;

    private WorkoutController workoutController;
    private Workout workout;
    private int workoutId;

    private int currentSet = 0;
    private int completedSets = 0;
    private boolean isResting = false;
    private boolean isTimerRunning = false;
    private CountDownTimer countDownTimer;

    // Timer durations (in milliseconds)
    private static final long REST_DURATION = 30000; // 30s de repos
    private static final long WORK_SET_DURATION = 60000; // 60s par set (modifiable)
    private long timeLeftInMillis = 0;

    private Vibrator vibrator;
    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_timer);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Workout Session");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        workoutController = new WorkoutController(this);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        toneGenerator = new ToneGenerator(AudioManager.STREAM_ALARM, 100);

        workoutId = getIntent().getIntExtra("WORKOUT_ID", -1);
        if (workoutId == -1) {
            Toast.makeText(this, "Error loading workout", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvExerciseName = findViewById(R.id.tv_exercise_name);
        tvCurrentSet = findViewById(R.id.tv_current_set);
        tvTimer = findViewById(R.id.tv_timer);
        tvInstruction = findViewById(R.id.tv_instruction);
        progressBar = findViewById(R.id.progress_bar);
        btnStartPause = findViewById(R.id.btn_start_pause);
        btnNextSet = findViewById(R.id.btn_next_set);
        btnFinish = findViewById(R.id.btn_finish);

        loadWorkout();

        btnStartPause.setOnClickListener(v -> toggleTimer());
        btnNextSet.setOnClickListener(v -> skipToNextSet());
        btnFinish.setOnClickListener(v -> confirmFinishWorkout());
    }

    private void loadWorkout() {
        workout = workoutController.getWorkout(workoutId);
        if (workout != null) {
            if ("planned".equals(workout.getStatus())) {
                workout.setStatus("in_progress");
                workoutController.updateWorkout(workout);
            }

            tvExerciseName.setText(workout.getExerciseName());
            progressBar.setMax(workout.getSets());
            progressBar.setProgress(0);

            tvCurrentSet.setText("Ready to Start");
            tvTimer.setText("--:--");
            tvInstruction.setText("Click START to begin Set 1\n" +
                                workout.getReps() + " reps at " + workout.getWeight() + " kg");

            btnStartPause.setText("Start");
            btnNextSet.setEnabled(false);

            timeLeftInMillis = WORK_SET_DURATION;
            updateTimerDisplay(); // Affiche 01:00 au départ
        } else {
            Toast.makeText(this, "Workout not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void toggleTimer() {
        if (isTimerRunning) {
            pauseTimer();
        } else {
            if (currentSet == 0) {
                startNewSet(); // Démarre le premier set et le timer de set
            } else {
                startTimer(); // Reprend le timer courant (set ou repos)
            }
        }
    }

    private void startNewSet() {
        currentSet++;
        isResting = false;
        timeLeftInMillis = WORK_SET_DURATION;

        tvCurrentSet.setText("Set " + currentSet + " / " + workout.getSets());
        tvInstruction.setText("Performing Set " + currentSet + "\nDo " + workout.getReps() +
                " reps at " + workout.getWeight() + " kg\n\nClick NEXT when done");

        btnStartPause.setEnabled(true);
        btnStartPause.setText("Pause");
        btnNextSet.setEnabled(true);
        btnNextSet.setText("Complete Set");

        progressBar.setProgress(currentSet - 1);

        startTimer(); // Lance le compte à rebours du set (décrémentation)
    }

    private void skipToNextSet() {
        pauseTimer();
        if (isResting) {
            // Sauter le repos -> prochain set
            startNewSet();
        } else {
            // Terminer le set actuel
            completedSets++;
            if (completedSets >= workout.getSets()) {
                completeWorkout();
            } else {
                startRestPeriod();
            }
        }
    }

    private void startRestPeriod() {
        isResting = true;
        timeLeftInMillis = REST_DURATION;

        tvInstruction.setText("Rest Time!\nPrepare for Set " + (currentSet + 1));
        btnNextSet.setEnabled(true);
        btnNextSet.setText("Skip Rest");
        btnStartPause.setEnabled(true);
        btnStartPause.setText("Pause");

        // Vibrate to signal rest start
        if (vibrator != null) {
            vibrator.vibrate(300);
        }
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 200);

        startTimer(); // Lance le compte à rebours de repos (30s)
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) { // tick chaque seconde
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                timeLeftInMillis = 0;
                updateTimerDisplay();
                onTimerComplete();
            }
        }.start();

        isTimerRunning = true;
        btnStartPause.setText("Pause");
    }

    private void pauseTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isTimerRunning = false;
        btnStartPause.setText("Resume");
    }

    private void onTimerComplete() {
        isTimerRunning = false;

        // Vibrate and beep to signal timer end
        if (vibrator != null) {
            vibrator.vibrate(500);
        }
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300);

        if (isResting) {
            // Fin du repos -> démarrer automatiquement le prochain set
            btnNextSet.setText("Next Set");
            startNewSet();
        } else {
            // Fin du set -> compter comme complété et passer au repos / terminer
            completedSets++;
            if (completedSets >= workout.getSets()) {
                completeWorkout();
            } else {
                startRestPeriod();
            }
        }
    }

    private void completeWorkout() {
        pauseTimer();

        tvCurrentSet.setText("Completed!");
        tvTimer.setText("00:00");
        tvInstruction.setText("Workout Complete! 💪\nGreat job!\n\n" +
                            "Completed " + completedSets + " / " + workout.getSets() + " sets");

        btnStartPause.setEnabled(false);
        btnNextSet.setEnabled(false);
        btnFinish.setText("Close");

        progressBar.setProgress(workout.getSets());

        // Update workout status and actual completed sets
        workout.setStatus("completed");
        workout.setSets(completedSets); // sauvegarder les sets réellement complétés
        workoutController.updateWorkout(workout);

        Toast.makeText(this, "Workout completed!", Toast.LENGTH_LONG).show();
    }

    private void confirmFinishWorkout() {
        if (completedSets >= workout.getSets()) {
            // Already completed, just close
            setResult(RESULT_OK);
            finish();
            return;
        }

        // Ask for confirmation if workout not complete
        new AlertDialog.Builder(this)
                .setTitle("Finish Workout?")
                .setMessage("You've completed " + completedSets + " out of " + workout.getSets() +
                          " sets.\n\nDo you want to finish the workout now?")
                .setPositiveButton("Finish", (dialog, which) -> {
                    pauseTimer();

                    // Update workout with actual completed sets
                    workout.setStatus("completed");
                    workout.setSets(completedSets);
                    workoutController.updateWorkout(workout);

                    Toast.makeText(this, "Workout saved with " + completedSets + " sets", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("Continue", null)
                .show();
    }

    private void updateTimerDisplay() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        if (toneGenerator != null) {
            toneGenerator.release();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        confirmFinishWorkout();
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        confirmFinishWorkout();
    }
}