package com.example.smartfit.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.R;
import com.example.smartfit.view.SignUpActivity;
import com.example.smartfit.controller.AuthController;

/**
 * VIEW - Login Activity
 * Handles user login
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsernameOrEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize controller
        authController = new AuthController(this);

        // Initialize views
        etUsernameOrEmail = findViewById(R.id.etUsernameOrEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        // Login button click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        // Sign up text click
        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
    }

    private void handleLogin() {
        String usernameOrEmail = etUsernameOrEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Call controller to handle login
        String result = authController.loginUser(usernameOrEmail, password);

        if (result.equals("SUCCESS")) {
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            // Go to Home Activity
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // Close login activity
        } else {
            // Show error message
            Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        // Disable back button on login screen
        // Or you can close the app
        super.onBackPressed();
        finishAffinity();
    }
}