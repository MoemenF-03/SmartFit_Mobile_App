package com.example.smartfit.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartfit.R;
import com.example.smartfit.controller.WorkoutController;
import com.example.smartfit.model.User;
import com.example.smartfit.model.Workout;
import com.example.smartfit.service.AIService;
import com.example.smartfit.utils.SessionManager;
import com.example.smartfit.database.UserDAO;
import java.util.List;

public class AICoachFragment extends Fragment {

    private TextView tvCoachTitle;
    private EditText etAskQuestion;
    private Button btnAskCoach;
    private TextView tvCoachResponse;
    private ProgressBar progressBar;

    private AIService aiService;
    private SessionManager sessionManager;
    private WorkoutController workoutController;
    private UserDAO userDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_coach, container, false);

        // Initialize services
        aiService = new AIService(requireContext());
        sessionManager = new SessionManager(requireContext());
        workoutController = new WorkoutController(requireContext());
        userDAO = new UserDAO(requireContext());

        // Initialize views
        tvCoachTitle = view.findViewById(R.id.tv_coach_title);
        etAskQuestion = view.findViewById(R.id.et_ask_question);
        btnAskCoach = view.findViewById(R.id.btn_ask_coach);
        tvCoachResponse = view.findViewById(R.id.tv_coach_response);
        progressBar = view.findViewById(R.id.progress_bar);

        // Set default suggestions
        showDefaultSuggestions();

        btnAskCoach.setOnClickListener(v -> askAICoach());

        return view;
    }

    private void askAICoach() {
        String question = etAskQuestion.getText().toString().trim();

        if (question.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a question", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnAskCoach.setEnabled(false);
        tvCoachResponse.setText("Thinking...");

        // Get user context
        String userContext = getUserContext();
        String workoutHistory = getWorkoutHistory();

        // Call AI service
        aiService.askCoach(question, userContext, workoutHistory, new AIService.AICallback() {
            @Override
            public void onSuccess(String response) {
                requireActivity().runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnAskCoach.setEnabled(true);
                    tvCoachResponse.setText(response);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnAskCoach.setEnabled(true);
                    tvCoachResponse.setText("Error: " + error);
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Build user context from profile data
     */
    private String getUserContext() {
        int userId = sessionManager.getUserId();
        User user = userDAO.getUserById(userId);

        StringBuilder context = new StringBuilder();
        context.append("Username: ").append(sessionManager.getUsername()).append("\n");

        // Add user fitness data (you mentioned you added these in signup)
        // Assuming you have these in SharedPreferences or User model
        String age = sessionManager.getUserAge(); // You'll need to add this method
        String weight = sessionManager.getUserWeight();
        String height = sessionManager.getUserHeight();
        String gender = sessionManager.getUserGender();

        if (age != null) context.append("Age: ").append(age).append(" years\n");
        if (weight != null) context.append("Weight: ").append(weight).append(" kg\n");
        if (height != null) context.append("Height: ").append(height).append(" cm\n");
        if (gender != null) context.append("Gender: ").append(gender).append("\n");

        // Add fitness level based on workout count
        int workoutCount = workoutController.getTotalWorkouts(userId);
        if (workoutCount == 0) {
            context.append("Fitness Level: Beginner (no workouts yet)");
        } else if (workoutCount < 10) {
            context.append("Fitness Level: Beginner (").append(workoutCount).append(" workouts)");
        } else if (workoutCount < 30) {
            context.append("Fitness Level: Intermediate (").append(workoutCount).append(" workouts)");
        } else {
            context.append("Fitness Level: Advanced (").append(workoutCount).append(" workouts)");
        }

        return context.toString();
    }

    /**
     * Get recent workout history
     */
    private String getWorkoutHistory() {
        int userId = sessionManager.getUserId();
        List<Workout> workouts = workoutController.getUserWorkouts(userId);

        if (workouts.isEmpty()) {
            return "No workout history yet. This is a new user.";
        }

        StringBuilder history = new StringBuilder();
        int count = Math.min(workouts.size(), 5); // Last 5 workouts

        for (int i = 0; i < count; i++) {
            Workout w = workouts.get(i);
            history.append("- ").append(w.getExerciseName())
                    .append(": ").append(w.getSets()).append(" sets × ")
                    .append(w.getReps()).append(" reps @ ")
                    .append(w.getWeight()).append(" kg (")
                    .append(w.getDate()).append(")\n");
        }

        // Add total volume
        double totalVolume = workoutController.getTotalVolume(userId);
        history.append("\nTotal Volume Lifted: ").append(String.format("%.1f", totalVolume)).append(" kg");

        return history.toString();
    }

    /**
     * Show default suggestions when no question is asked
     */
    private void showDefaultSuggestions() {
        String suggestions = "💡 **Quick Tips:**\n\n" +
                "Ask me anything about:\n" +
                "• Workout routines for your goals\n" +
                "• Proper exercise form\n" +
                "• Progressive overload strategies\n" +
                "• Nutrition advice\n" +
                "• Recovery and rest days\n" +
                "• Exercise alternatives\n\n" +
                "Example questions:\n" +
                "- \"How can I improve my bench press?\"\n" +
                "- \"What's a good beginner workout split?\"\n" +
                "- \"How much protein should I eat?\"";

        tvCoachResponse.setText(suggestions);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (aiService != null) {
            aiService.shutdown();
        }
    }
}