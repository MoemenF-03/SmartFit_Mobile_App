package com.example.smartfit.view;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartfit.databinding.ActivityMainBinding;

/**
 * VIEWBINDING EXAMPLE
 *
 * Demonstrates the line: ActivityMainBinding.inflate(getLayoutInflater())
 *
 * EXPLANATION:
 *
 * 1. ActivityMainBinding:
 *    - Auto-generated class based on activity_main.xml
 *    - Contains type-safe references to all views with IDs
 *    - Generated at compile time
 *
 * 2. inflate():
 *    - Static method that creates binding instance
 *    - Converts XML layout to View objects
 *    - Returns binding object with view references
 *
 * 3. getLayoutInflater():
 *    - Gets LayoutInflater from Activity
 *    - LayoutInflater converts XML to View hierarchy
 *    - System service provided by Android
 *
 * COMPARISON:
 *
 * OLD WAY (findViewById):
 *   setContentView(R.layout.activity_main);
 *   TextView textView = findViewById(R.id.textView);
 *   Button button = findViewById(R.id.button);
 *   // Potential NullPointerException if ID wrong
 *   // No compile-time safety
 *
 * NEW WAY (ViewBinding):
 *   ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
 *   setContentView(binding.getRoot());
 *   binding.textView.setText("Hello");
 *   binding.button.setOnClickListener(...);
 *   // Type-safe, no NullPointerException
 *   // Compile-time errors if view doesn't exist
 */
public class ViewBindingExampleActivity extends AppCompatActivity {

    // Declare binding variable
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // STEP 1: Inflate the binding
        // ActivityMainBinding.inflate() converts activity_main.xml to View objects
        // getLayoutInflater() provides the system's LayoutInflater
        binding = ActivityMainBinding.inflate(getLayoutInflater());

        // STEP 2: Set the content view using binding's root
        // binding.getRoot() returns the root view of the layout
        setContentView(binding.getRoot());

        // STEP 3: Access views directly from binding (no findViewById needed!)
        // binding.textView is equivalent to findViewById(R.id.textView)
        // but it's type-safe and null-safe

        // Example usage:
        // binding.textView.setText("Welcome to SmartFit");
        // binding.button.setOnClickListener(v -> {
        //     // Handle click
        // });
    }

    /**
     * DETAILED BREAKDOWN OF: ActivityMainBinding.inflate(getLayoutInflater())
     *
     * ActivityMainBinding:
     *   - Class name based on XML file: activity_main.xml → ActivityMainBinding
     *   - Auto-generated in build/generated/data_binding_base_class_source_out/
     *   - Contains fields for every view with an ID in the XML
     *
     * inflate():
     *   - Static method signature: public static ActivityMainBinding inflate(LayoutInflater inflater)
     *   - Creates new instance of binding class
     *   - Inflates the XML layout
     *   - Binds all view references
     *
     * getLayoutInflater():
     *   - Method from Activity class
     *   - Returns: LayoutInflater instance
     *   - LayoutInflater reads XML and creates View objects
     *   - Connected to current Activity's window
     *
     * FLOW:
     * 1. getLayoutInflater() → Returns LayoutInflater
     * 2. ActivityMainBinding.inflate(inflater) → Creates binding + inflates XML
     * 3. Returns binding object with all view references populated
     * 4. setContentView(binding.getRoot()) → Sets the inflated view as activity content
     */
}

/**
 * TO ENABLE VIEWBINDING IN YOUR PROJECT:
 *
 * Add to build.gradle (Module: app):
 *
 * android {
 *     ...
 *     buildFeatures {
 *         viewBinding true
 *     }
 * }
 *
 * Then sync Gradle and rebuild project.
 */