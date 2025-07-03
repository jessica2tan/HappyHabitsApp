package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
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

import java.util.ArrayList;
import java.util.List;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity";

    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonViewData;
    private Button buttonEditHabit; // Declare the new button

    private HabitDbHelper dbHelper;
    private List<Habit> habitList;
    private List<String> habitNamesForSpinner;

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;

    private int preselectedHabitId = -1;
    private Habit currentlySelectedHabitInSpinner = null; // To store the currently selected habit from spinner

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
        habitNamesForSpinner = new ArrayList<>();

        spinnerSelectHabitForScore = findViewById(R.id.spinnerSelectHabitForScore);
        editTextScoreValue = findViewById(R.id.editTextScoreValue);
        editTextScoreExplanation = findViewById(R.id.editTextScoreExplanation);
        buttonSubmitScore = findViewById(R.id.buttonSubmitScore);
        buttonViewData = findViewById(R.id.buttonViewData);
        buttonEditHabit = findViewById(R.id.buttonEditHabit); // Initialize the new button

        loadHabitsIntoSpinner(); // This will also handle initial preselection if preselectedHabitId is set

        // Listener for the spinner to update button visibility when selection changes
        spinnerSelectHabitForScore.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < habitList.size()) {
                    currentlySelectedHabitInSpinner = habitList.get(position);
                    updateEditButtonVisibility();
                } else {
                    currentlySelectedHabitInSpinner = null;
                    updateEditButtonVisibility(); // Hide if invalid selection
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility();
            }
        });


        buttonSubmitScore.setOnClickListener(v -> submitScore());

        if (buttonViewData != null) {
            buttonViewData.setOnClickListener(v -> {
                // Keep existing logic for buttonViewData
                if (currentlySelectedHabitInSpinner != null) {
                    Log.d(TAG, "View Data clicked for: " + currentlySelectedHabitInSpinner.getName() + " with ID: " + currentlySelectedHabitInSpinner.getId());
                    Intent vizIntent = new Intent(AddDataActivity.this, VizActivity.class);
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_NAME, currentlySelectedHabitInSpinner.getName());
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(vizIntent);
                } else {
                    Toast.makeText(this, "Please select a habit to view its data.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.e(TAG, "buttonViewData not found. Check XML ID.");
        }

        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) {
                    Log.d(TAG, "Edit Habit button clicked for habit ID: " + currentlySelectedHabitInSpinner.getId());
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    // Pass the ID of the habit to be edited
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(editIntent);
                } else {
                    Toast.makeText(AddDataActivity.this, "This habit cannot be edited or no habit selected.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.e(TAG, "buttonEditHabit not found. Check XML ID.");
        }


        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data);
        if (bottomNavigationView != null) {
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
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    // This now acts as "Add New Habit"
                    Intent addHabitIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    startActivity(addHabitIntent);
                    // No EXTRA_EDIT_HABIT_ID is passed, so AddHabitActivity will be in "add" mode.
                    return true;
                }
                return false;
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationView_add_data NOT FOUND in AddDataActivity.");
        }

        // Initial check for button visibility based on preselectedHabitId
        // This is important if a habit is preselected when the activity starts
        if (preselectedHabitId != -1) {
            // Find the preselected habit in the list to get its full object
            for (Habit habit : habitList) {
                if (habit.getId() == preselectedHabitId) {
                    currentlySelectedHabitInSpinner = habit;
                    break;
                }
            }
        }
        updateEditButtonVisibility(); // Call this to set initial visibility

    }

    private void updateEditButtonVisibility() {
        if (buttonEditHabit != null) {
            if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) {
                buttonEditHabit.setVisibility(View.VISIBLE);
            } else {
                buttonEditHabit.setVisibility(View.GONE);
            }
        }
    }

    private void loadHabitsIntoSpinner() {
        habitList = dbHelper.getAllHabits();
        habitNamesForSpinner.clear();
        currentlySelectedHabitInSpinner = null; // Reset when reloading

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            buttonSubmitScore.setEnabled(false);
            if (buttonViewData != null) buttonViewData.setEnabled(false);
            if (buttonEditHabit != null) buttonEditHabit.setVisibility(View.GONE); // Also hide edit button
            spinnerSelectHabitForScore.setEnabled(false);
            return;
        } else {
            buttonSubmitScore.setEnabled(true);
            if (buttonViewData != null) buttonViewData.setEnabled(true);
            spinnerSelectHabitForScore.setEnabled(true);
        }

        int selectionIndex = 0;
        for (int i = 0; i < habitList.size(); i++) {
            Habit habit = habitList.get(i);
            habitNamesForSpinner.add(habit.getName());
            if (preselectedHabitId != -1 && habit.getId() == preselectedHabitId) {
                selectionIndex = i;
                currentlySelectedHabitInSpinner = habit; // Store the preselected habit
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        if (!habitList.isEmpty()) {
            spinnerSelectHabitForScore.setSelection(selectionIndex);
            // If no preselection, and list isn't empty, the first item will be selected by default
            // The onItemSelected listener will then set currentlySelectedHabitInSpinner
            if (currentlySelectedHabitInSpinner == null && selectionIndex == 0) { // If first item is selected by default and not preselected
                currentlySelectedHabitInSpinner = habitList.get(0);
            }
        }
        updateEditButtonVisibility(); // Update button visibility after loading and potentially selecting
    }

    private void submitScore() {
        // Use currentlySelectedHabitInSpinner instead of re-fetching from spinner
        if (currentlySelectedHabitInSpinner == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }
        int habitIdFk = currentlySelectedHabitInSpinner.getId();
        String habitName = currentlySelectedHabitInSpinner.getName();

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
        long newRowId = dbHelper.insertScore(habitIdFk, habitName, scoreValue, explanation);

        if (newRowId != -1) {
            Toast.makeText(this, "Score submitted successfully!", Toast.LENGTH_SHORT).show();
            Log.i(TAG, "Score submitted. Habit: " + habitName + ", Score: " + scoreValue + ", Row ID: " + newRowId);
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
        if (item.getItemId() == android.R.id.home) {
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