package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
// Toast can be removed if not used for debugging the ID, or kept for future use.
// import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class VizActivity extends AppCompatActivity {

    private static final String TAG = "VizActivity";
    public static final String EXTRA_SELECTED_HABIT_NAME = "SELECTED_HABIT_NAME"; // Key for habit name
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";   // Key for habit ID

    private Toolbar toolbar;
    private String selectedHabitName = "Selected Habit"; // Default title
    private int selectedHabitId = -1; // Variable to store the received habit ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viz);

        toolbar = findViewById(R.id.toolbar_viz);
        setSupportActionBar(toolbar);

        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_SELECTED_HABIT_NAME)) {
                selectedHabitName = intent.getStringExtra(EXTRA_SELECTED_HABIT_NAME);
            } else {
                Log.w(TAG, "No habit name passed to VizActivity. Using default title for name.");
                // Consider how to handle if name is missing - maybe finish() or show generic error
            }

            // RETRIEVE THE HABIT ID HERE
            if (intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
                selectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1); // -1 is a default if not found
                Log.d(TAG, "Received Habit ID: " + selectedHabitId);
                // You can add a Toast for quick verification during development:
                // Toast.makeText(this, "Habit ID: " + selectedHabitId, Toast.LENGTH_SHORT).show();
            } else {
                Log.w(TAG, "No habit ID passed to VizActivity. Visualization might not work correctly.");
                // Consider how to handle if ID is missing (e.g., finish activity, show error message)
                // selectedHabitId will remain -1 in this case.
            }
        } else {
            Log.e(TAG, "Intent was null when starting VizActivity. Cannot retrieve extras.");
            // This case is unlikely if started normally but good for robustness.
        }

        // Enable the Up button (back arrow)
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            // Set dynamic title using the retrieved habit name
            if (selectedHabitName != null && !selectedHabitName.equals("Selected Habit")) {
                actionBar.setTitle(selectedHabitName + " Data");
            } else {
                actionBar.setTitle("Habit Data"); // Fallback title
            }
        } else {
            Log.e(TAG, "ActionBar not found for VizActivity!");
        }

        Log.d(TAG, "VizActivity onCreate completed. Toolbar set. Habit Name: " + selectedHabitName + ", Habit ID: " + selectedHabitId);

        // Now you can use 'selectedHabitId' to fetch data for this specific habit
        // from your database or other data source to populate your visualization.
        // Example: loadDataForHabit(selectedHabitId);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.viz_toolbar_menu, menu); // Inflate your menu
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == android.R.id.home) {
            Log.d(TAG, "Up button (back arrow) clicked. Navigating to AddDataActivity.");
            Intent addDataIntent = new Intent(VizActivity.this, AddDataActivity.class);
            // If AddDataActivity needs the habit ID to be pre-selected when returning, pass it back.
            // This helps if the user was on a specific habit in AddDataActivity before coming here.
            if (selectedHabitId != -1) { // Only pass it if we successfully received it
                addDataIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
            }
            addDataIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(addDataIntent);
            finish();
            return true;
        } else if (itemId == R.id.action_home_viz) {
            Log.d(TAG, "Home icon clicked. Navigating to HomeActivity.");
            Intent homeIntent = new Intent(VizActivity.this, HomeActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Example placeholder for where you'd load data using the ID:
    // private void loadDataForHabit(int habitId) {
    //     if (habitId == -1) {
    //         Log.e(TAG, "Cannot load data: Habit ID is invalid.");
    //         // Show error to user or handle appropriately
    //         return;
    //     }
    //     Log.d(TAG, "Would now load data for habit ID: " + habitId);
    //     // ... your data loading logic here ...
    // }
}