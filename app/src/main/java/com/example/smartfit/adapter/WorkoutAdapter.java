package com.example.smartfit.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartfit.R;
import com.example.smartfit.model.Workout;
import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    private List<Workout> workouts;
    private OnWorkoutClickListener listener;

    public interface OnWorkoutClickListener {
        void onWorkoutClick(Workout workout);
        void onWorkoutLongClick(Workout workout);
        void onStartWorkout(Workout workout);
    }

    public WorkoutAdapter(List<Workout> workouts, OnWorkoutClickListener listener) {
        this.workouts = workouts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout workout = workouts.get(position);
        holder.bind(workout, listener);
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    public void updateWorkouts(List<Workout> newWorkouts) {
        this.workouts = newWorkouts;
        notifyDataSetChanged();
    }

    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        private TextView tvExerciseName;
        private TextView tvDetails;
        private TextView tvVolume;
        private TextView tvDate;
        private TextView tvStatus;
        private Button btnStart;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tv_exercise_name);
            tvDetails = itemView.findViewById(R.id.tv_details);
            tvVolume = itemView.findViewById(R.id.tv_volume);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            btnStart = itemView.findViewById(R.id.btn_start_workout);
        }

        public void bind(Workout workout, OnWorkoutClickListener listener) {
            tvExerciseName.setText(workout.getExerciseName());
            tvDetails.setText(workout.getSets() + " sets × " + workout.getReps() + " reps @ " + workout.getWeight() + " kg");
            tvVolume.setText("Volume: " + String.format("%.1f", workout.getTotalVolume()) + " kg");
            tvDate.setText(workout.getDate());

            // Show status
            String status = workout.getStatus() != null ? workout.getStatus() : "planned";
            if (status.equals("completed")) {
                tvStatus.setText("✓ Completed");
                tvStatus.setTextColor(0xFF4CAF50); // Green
                btnStart.setVisibility(View.GONE);
            } else if (status.equals("in_progress")) {
                tvStatus.setText("⏱ In Progress");
                tvStatus.setTextColor(0xFFFF9800); // Orange
                btnStart.setText("Resume");
                btnStart.setVisibility(View.VISIBLE);
            } else {
                tvStatus.setText("○ Planned");
                tvStatus.setTextColor(0xFF999999); // Gray
                btnStart.setText("Start");
                btnStart.setVisibility(View.VISIBLE);
            }

            // Click to edit
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onWorkoutClick(workout);
                }
            });

            // Long click to delete
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onWorkoutLongClick(workout);
                    return true;
                }
                return false;
            });

            // Start button click
            btnStart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStartWorkout(workout);
                }
            });
        }
    }
}