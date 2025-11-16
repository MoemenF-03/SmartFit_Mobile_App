package com.example.smartfit.view;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.R;
import com.example.smartfit.utils.SessionManager;

/**
 * VIEW - Splash Activity
 * First screen - checks if user is logged in
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        sessionManager = new SessionManager(this);

        // Delay and check login status
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                checkLoginStatus();
            }
        }, SPLASH_DELAY);
    }

    private void checkLoginStatus() {
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            // User is logged in - go to Home
            intent = new Intent(SplashActivity.this, HomeActivity.class);
        } else {
            // User not logged in - go to Login
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(intent);
        finish();
    }
}