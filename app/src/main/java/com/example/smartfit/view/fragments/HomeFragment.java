package com.example.smartfit.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartfit.R;
import com.example.smartfit.utils.SessionManager;

public class HomeFragment extends Fragment {

    private TextView tvWelcome;
    private TextView tvInfo;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        sessionManager = new SessionManager(requireContext());

        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvInfo = view.findViewById(R.id.tvInfo);

        // Display welcome message with username
        String username = sessionManager.getUsername();
        tvWelcome.setText("Welcome, " + username + "!");

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment becomes visible
        if (sessionManager != null) {
            String username = sessionManager.getUsername();
            tvWelcome.setText("Welcome, " + username + "!");
        }
    }
}