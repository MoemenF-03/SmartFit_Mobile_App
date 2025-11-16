package com.example.smartfit.view;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.smartfit.R;
import com.example.smartfit.controller.AuthController;
import com.example.smartfit.utils.SessionManager;
import com.example.smartfit.view.fragments.HomeFragment;
import com.example.smartfit.view.fragments.WorkoutsFragment;
import com.example.smartfit.view.fragments.ProgressFragment;
import com.example.smartfit.view.fragments.AICoachFragment;
import com.example.smartfit.view.fragments.SettingsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private AuthController authController;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize managers
        sessionManager = new SessionManager(this);
        authController = new AuthController(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SmartFit");
        }

        // Initialize bottom navigation
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Load default fragment (Home) on first launch
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
        }

        // Set navigation item selection listener
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_workouts) {
                selectedFragment = new WorkoutsFragment();
            } else if (itemId == R.id.nav_progress) {
                selectedFragment = new ProgressFragment();
            } else if (itemId == R.id.nav_ai_coach) {
                selectedFragment = new AICoachFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data when activity resumes
        if (!sessionManager.isLoggedIn()) {
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Save state if needed in future phases
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up database connections if needed
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }
}