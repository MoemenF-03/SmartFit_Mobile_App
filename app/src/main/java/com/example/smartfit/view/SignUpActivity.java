package com.example.smartfit.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartfit.R;
import com.example.smartfit.model.User;
import com.example.smartfit.database.UserDAO;
import com.example.smartfit.view.LoginActivity;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etUsername, etEmail, etPassword;
    private TextInputEditText etAge, etHeight, etBodyWeight;
    private AutoCompleteTextView etGender;
    private Button btnSignUp;
    private TextView tvLoginLink;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize views
        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etBodyWeight = findViewById(R.id.etBodyWeight);
        etGender = findViewById(R.id.etGender);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        // Initialize database helper
        userDAO = new UserDAO(this);

        // Setup Gender Dropdown
        setupGenderDropdown();

        // Set click listeners
        btnSignUp.setOnClickListener(v -> handleSignUp());
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setupGenderDropdown() {
        String[] genders = new String[]{"Male", "Female"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                genders
        );
        etGender.setAdapter(adapter);
    }

    private void handleSignUp() {
        // Get input values
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String bodyWeightStr = etBodyWeight.getText().toString().trim();
        String gender = etGender.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(fullName, username, email, password, ageStr, heightStr, bodyWeightStr, gender)) {
            return;
        }

        // Check if username/email already exist
        if (userDAO.isUsernameExists(username)) {
            etUsername.setError("Username already taken");
            etUsername.requestFocus();
            return;
        }
        if (userDAO.isEmailExists(email)) {
            etEmail.setError("Email already registered");
            etEmail.requestFocus();
            return;
        }

        // Parse numeric values
        int age = Integer.parseInt(ageStr);
        double height = Double.parseDouble(heightStr);
        double bodyWeight = Double.parseDouble(bodyWeightStr);

        // Create user object
        User user = new User(username, email, password, fullName);
        user.setAge(age);
        user.setHeight(height);
        user.setBodyWeight(bodyWeight);
        user.setGender(gender);

        // Insert user into database
        long result = userDAO.registerUser(user);

        if (result != -1) {
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Username or email may already exist.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String fullName, String username, String email, String password,
                                   String age, String height, String bodyWeight, String gender) {
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(age)) {
            etAge.setError("Age is required");
            etAge.requestFocus();
            return false;
        }

        try {
            int ageValue = Integer.parseInt(age);
            if (ageValue < 13 || ageValue > 120) {
                etAge.setError("Please enter a valid age (13-120)");
                etAge.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etAge.setError("Please enter a valid age");
            etAge.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(height)) {
            etHeight.setError("Height is required");
            etHeight.requestFocus();
            return false;
        }

        try {
            double heightValue = Double.parseDouble(height);
            if (heightValue < 50 || heightValue > 300) {
                etHeight.setError("Please enter a valid height (50-300 cm)");
                etHeight.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etHeight.setError("Please enter a valid height");
            etHeight.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(bodyWeight)) {
            etBodyWeight.setError("Weight is required");
            etBodyWeight.requestFocus();
            return false;
        }

        try {
            double weightValue = Double.parseDouble(bodyWeight);
            if (weightValue < 20 || weightValue > 500) {
                etBodyWeight.setError("Please enter a valid weight (20-500 kg)");
                etBodyWeight.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etBodyWeight.setError("Please enter a valid weight");
            etBodyWeight.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(gender)) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            etGender.requestFocus();
            return false;
        }

        return true;
    }
}
