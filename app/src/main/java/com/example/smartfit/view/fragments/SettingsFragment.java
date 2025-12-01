package com.example.smartfit.view.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartfit.R;
import com.example.smartfit.service.WorkoutReminderService;
import com.example.smartfit.utils.AlarmManagerHelper;
import com.example.smartfit.utils.SessionManager;
import com.example.smartfit.view.LoginActivity;

/**
 * SETTINGS FRAGMENT - With Service Integration
 *
 * Demonstrates:
 * - Starting/stopping services
 * - Scheduling alarms
 * - Context usage (requireContext() in fragments)
 */
public class SettingsFragment extends Fragment {

    private TextView tvSettingsTitle;
    private TextView tvUsername;
    private TextView tvEmail;
    private Switch switchDailyReminder;
    private Button btnStartService;
    private Button btnStopService;
    private Button btnLogout;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        sessionManager = new SessionManager(requireContext());

        tvSettingsTitle = view.findViewById(R.id.tv_settings_title);
        tvUsername = view.findViewById(R.id.tv_username);
        tvEmail = view.findViewById(R.id.tv_email);
        switchDailyReminder = view.findViewById(R.id.switch_daily_reminder);
        btnStartService = view.findViewById(R.id.btn_start_service);
        btnStopService = view.findViewById(R.id.btn_stop_service);
        btnLogout = view.findViewById(R.id.btn_logout);

        // Display user info
        tvUsername.setText("Username: " + sessionManager.getUsername());
        tvEmail.setText("Email: " + sessionManager.getEmail());

        // Daily reminder switch
        switchDailyReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Schedule daily reminder at 8 PM
                AlarmManagerHelper.scheduleDailyReminder(requireContext(), 20, 0);
                Toast.makeText(requireContext(), "Daily reminder set for 8:00 PM", Toast.LENGTH_SHORT).show();
            } else {
                AlarmManagerHelper.cancelReminders(requireContext());
                Toast.makeText(requireContext(), "Daily reminders cancelled", Toast.LENGTH_SHORT).show();
            }
        });

        // Start service button
        btnStartService.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(requireContext(), WorkoutReminderService.class);
            requireContext().startService(serviceIntent);
            Toast.makeText(requireContext(), "Service started", Toast.LENGTH_SHORT).show();
        });

        // Stop service button
        btnStopService.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(requireContext(), WorkoutReminderService.class);
            requireContext().stopService(serviceIntent);
            Toast.makeText(requireContext(), "Service stopped", Toast.LENGTH_SHORT).show();
        });

        // Logout button
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    /**
     * CONTEXT EXPLANATION IN FRAGMENTS:
     *
     * In Fragments, we don't use 'this' for context because Fragment is not a Context.
     *
     * Instead we use:
     *
     * 1. requireContext():
     *    - Returns Activity context (guaranteed non-null)
     *    - Throws exception if fragment not attached
     *    - Use for: Most operations requiring context
     *
     * 2. getContext():
     *    - Returns Activity context (can be null)
     *    - Returns null if fragment not attached
     *    - Use for: When you want to check if fragment is attached
     *
     * 3. requireActivity():
     *    - Returns host Activity (guaranteed non-null)
     *    - Use for: Activity-specific operations
     *
     * 4. getActivity():
     *    - Returns host Activity (can be null)
     *    - Use for: When you want to check if fragment is attached
     *
     * COMPARISON:
     * Activity:          this or getApplicationContext()
     * Fragment:          requireContext() or requireActivity()
     * Service:           this or getApplicationContext()
     * BroadcastReceiver: context parameter from onReceive()
     */
}