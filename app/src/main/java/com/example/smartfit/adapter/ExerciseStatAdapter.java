package com.example.smartfit.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartfit.R;
import com.example.smartfit.model.ExerciseStat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExerciseStatAdapter extends RecyclerView.Adapter<ExerciseStatAdapter.ViewHolder> {

    private List<ExerciseStat> stats;

    public ExerciseStatAdapter(List<ExerciseStat> stats) {
        this.stats = (stats != null) ? stats : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (stats == null || stats.isEmpty()) {
            holder.tvExerciseName.setText("Aucune donnée");
            holder.tvExerciseDetails.setText("");
            holder.tvWorkoutCount.setText("");
            return;
        }
        ExerciseStat stat = stats.get(position);
        holder.tvExerciseName.setText(stat.getExerciseName());
        holder.tvExerciseDetails.setText(String.format(Locale.getDefault(),
                "Volume: %.1f kg", stat.getTotalVolume()));
        holder.tvWorkoutCount.setText(String.format(Locale.getDefault(),
                "%dx", stat.getCount()));
    }

    @Override
    public int getItemCount() {
        return (stats != null && !stats.isEmpty()) ? stats.size() : 1; // 1 pour l'état vide
    }

    public void updateStats(List<ExerciseStat> newStats) {
        this.stats = (newStats != null) ? newStats : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvExerciseName;
        TextView tvExerciseDetails;
        TextView tvWorkoutCount;

        ViewHolder(View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tvExerciseName);
            tvExerciseDetails = itemView.findViewById(R.id.tvExerciseDetails);
            tvWorkoutCount = itemView.findViewById(R.id.tvWorkoutCount);
        }
    }
}
