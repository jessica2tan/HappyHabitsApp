package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
// import com.google.android.material.navigation.NavigationBarView; // Not used currently

import java.util.ArrayList;
// import java.util.HashMap; // habitNameToIdMap is not strictly needed if we get Habit from list
import java.util.List;
// import java.util.Map; // habitNameToIdMap is not strictly needed

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity";

    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    // private Button buttonBackToHabitTableFromData; // This button is being changed or removed
    private Button buttonViewData; // New or repurposed button

    private HabitDbHelper dbHelper;
    private List<Habit> habitList;
    // private Map<String, Integer> habitNameToIdMap; // Can be removed if using habitList directly
    private List<String> habitNamesForSpinner;


    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;

    private int preselectedHabitId = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);

        toolbar = findViewById(R.id.toolbar_add_data);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Habit Data");
        }
        Log.d(TAG, "Toolbar initialized and set.");

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1);
            Log.d(TAG, "Received preselected habit ID: " + preselectedHabitId);
        }

        dbHelper = new HabitDbHelper(this);
        habitList = new ArrayList<>();
        // habitNameToIdMap = new HashMap<>(); // Not strictly needed
        habitNamesForSpinner = new ArrayList<>();

        spinnerSelectHabitForScore = findViewById(R.id.spinnerSelectHabitForScore);
        editTextScoreValue = findViewById(R.id.editTextScoreValue);
        editTextScoreExplanation = findViewById(R.id.editTextScoreExplanation);
        buttonSubmitScore = findViewById(R.id.buttonSubmitScore);
        buttonViewData = findViewById(R.id.buttonViewData); // Get reference to the new/changed button ID

        loadHabitsIntoSpinner();

        buttonSubmitScore.setOnClickListener(v -> submitScore());

        // Set OnClickListener for the "View Data" button
        if (buttonViewData != null) {
            buttonViewData.setOnClickListener(v -> {
                if (spinnerSelectHabitForScore.getSelectedItem() == null || habitList.isEmpty()) {
                    Toast.makeText(this, "Please select a habit to view its data.", Toast.LENGTH_SHORT).show();
                    return;
                }

                int selectedPosition = spinnerSelectHabitForScore.getSelectedItemPosition();
                if (selectedPosition < 0 || selectedPosition >= habitList.size()) {
                    Toast.makeText(this, "Error: Invalid habit selection.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Invalid selected position in spinner: " + selectedPosition);
                    return;
                }

                Habit selectedHabit = habitList.get(selectedPosition);

                if (selectedHabit != null) {
                    Log.d(TAG, "View Data clicked for: " + selectedHabit.getName() + " with ID: " + selectedHabit.getId());
                    Intent vizIntent = new Intent(AddDataActivity.this, VizActivity.class);
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_NAME, selectedHabit.getName());
                    // USE THE NEW CONSTANT FROM VIZACTIVITY HERE
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_ID, selectedHabit.getId());
                    startActivity(vizIntent);
                } else {
                    Toast.makeText(this, "Error: Could not retrieve habit details.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Selected habit is null even with valid position.");
                }
            });
        } else {
            Log.e(TAG, "buttonViewData not found. Check XML ID.");
        }


        // If you repurposed the buttonBackToHabitTableFromData, its original listener is no longer needed.
        // If you kept it as a separate button, its original listener would remain:
        /*
        Button buttonBackToHabitTableFromData = findViewById(R.id.buttonBackToHabitTableFromData);
        if (buttonBackToHabitTableFromData != null) {
            buttonBackToHabitTableFromData.setOnClickListener(v -> {
                Intent backIntent = new Intent(AddDataActivity.this, HomeActivity.class);
                backIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(backIntent);
                finish();
            });
        }
        */

        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data);
        if (bottomNavigationView != null) {
            // ... (your existing bottom navigation view setup) ...
            Log.d(TAG, "onCreate: bottomNavigationView FOUND.");
            if (bottomNavigationView.getMenu().size() > 0) {
                bottomNavigationView.setSelectedItemId(R.id.navigation_record_data);
            } else {
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty for AddDataActivity.");
            }

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    Intent homeIntent = new Intent(AddDataActivity.this, HomeActivity.class);
                    homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(homeIntent);
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    return true; // Already on this screen
                } else if (itemId == R.id.navigation_add_habit) {
                    Intent addHabitIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    // Decide if you want to finish AddDataActivity when going to AddHabitActivity
                    // addHabitIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    // finish();
                    startActivity(addHabitIntent);
                    return true;
                }
                return false;
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationView_add_data NOT FOUND in AddDataActivity.");
        }
    }

    private void loadHabitsIntoSpinner() {
        habitList = dbHelper.getAllHabits();
        habitNamesForSpinner.clear();

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            buttonSubmitScore.setEnabled(false);
            if (buttonViewData != null) buttonViewData.setEnabled(false); // Disable view data if no habits
            spinnerSelectHabitForScore.setEnabled(false);
            return;
        } else {
            buttonSubmitScore.setEnabled(true);
            if (buttonViewData != null) buttonViewData.setEnabled(true); // Enable view data if habits exist
            spinnerSelectHabitForScore.setEnabled(true);
        }

        int selectionIndex = 0;
        for (int i = 0; i < habitList.size(); i++) {
            Habit habit = habitList.get(i);
            habitNamesForSpinner.add(habit.getName());
            if (preselectedHabitId != -1 && habit.getId() == preselectedHabitId) {
                selectionIndex = i;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        if (!habitList.isEmpty()) {
            spinnerSelectHabitForScore.setSelection(selectionIndex);
        }
    }

    private void submitScore() {
        if (spinnerSelectHabitForScore.getSelectedItem() == null || habitList.isEmpty()) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = spinnerSelectHabitForScore.getSelectedItemPosition();
        Habit selectedHabit = null;
        if (selectedPosition >= 0 && selectedPosition < habitList.size()) {
            selectedHabit = habitList.get(selectedPosition);
        }

        if (selectedHabit == null) {
            Toast.makeText(this, "Error: Could not retrieve selected habit details.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Selected habit from spinner position " + selectedPosition + " is null or out of bounds for submitScore.");
            return;
        }
        int habitIdFk = selectedHabit.getId();

        String scoreString = editTextScoreValue.getText().toString().trim();
        if (scoreString.isEmpty()) {
            editTextScoreValue.setError("Score cannot be empty.");
            Toast.makeText(this, "Please enter a score.", Toast.LENGTH_SHORT).show();
            return;
        }

        int scoreValue;
        try {
            scoreValue = Integer.parseInt(scoreString);
        } catch (NumberFormatException e) {
            editTextScoreValue.setError("Invalid score format.");
            Toast.makeText(this, "Please enter a valid number for the score.", Toast.LENGTH_SHORT).show();
            return;
        }

        String explanation = editTextScoreExplanation.getText().toString().trim();
        long newRowId = dbHelper.insertScore(habitIdFk, selectedHabit.getName(), scoreValue, explanation);

        if (newRowId != -1) {
            Toast.makeText(this, "Score submitted successfully!", Toast.LENGTH_SHORT).show();
            Log.i(TAG, "Score submitted. Habit: " + selectedHabit.getName() + ", Score: " + scoreValue + ", Row ID: " + newRowId);
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            editTextScoreValue.requestFocus();
        } else {
            Toast.makeText(this, "Failed to submit score.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Failed to insert score into database.");
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { // Handles Up arrow from Toolbar
            // Navigate to HomeActivity as per typical "Up" behavior from this screen
            Intent intent = new Intent(AddDataActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}