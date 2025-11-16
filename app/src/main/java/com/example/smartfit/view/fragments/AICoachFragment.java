package com.example.smartfit.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartfit.R;

public class AICoachFragment extends Fragment {

    private TextView tvCoachTitle;
    private EditText etAskQuestion;
    private Button btnAskCoach;
    private TextView tvCoachResponse;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_coach, container, false);

        tvCoachTitle = view.findViewById(R.id.tv_coach_title);
        etAskQuestion = view.findViewById(R.id.et_ask_question);
        btnAskCoach = view.findViewById(R.id.btn_ask_coach);
        tvCoachResponse = view.findViewById(R.id.tv_coach_response);

        btnAskCoach.setOnClickListener(v -> {
            // TODO: Implement AI API call in next phase
            tvCoachResponse.setText("AI Coach feature coming soon!");
        });

        return view;
    }
}