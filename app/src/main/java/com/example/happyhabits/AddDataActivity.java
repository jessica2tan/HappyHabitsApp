package com.example.happyhabits; // Make sure this matches your package

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit; // You'll need your Habit model

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity"; // For logging

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonBackToHabitTableFromData;

    private HabitDbHelper dbHelper;
    private List<Habit> habitList; // To store loaded habits
    private Map<String, Integer> habitNameToIdMap; // To easily get ID from selected name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);

        dbHelper = new HabitDbHelper(this);
        habitList = new ArrayList<>();
        habitNameToIdMap = new HashMap<>();

        // Initialize Views
        spinnerSelectHabitForScore = findViewById(R.id.spinnerSelectHabitForScore);
        editTextScoreValue = findViewById(R.id.editTextScoreValue);
        editTextScoreExplanation = findViewById(R.id.editTextScoreExplanation);
        buttonSubmitScore = findViewById(R.id.buttonSubmitScore);
        buttonBackToHabitTableFromData = findViewById(R.id.buttonBackToHabitTableFromData);

        loadHabitsIntoSpinner();

        buttonSubmitScore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitScore();
            }
        });

        buttonBackToHabitTableFromData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddDataActivity.this, BackendTestHabitTableActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish(); // Close this activity
            }
        });
    }

    private void loadHabitsIntoSpinner() {
        habitList = dbHelper.getAllHabits(); // Make sure getAllHabits() is public in HabitDbHelper
        List<String> habitNames = new ArrayList<>();

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            // Optionally, disable the form or guide the user
            buttonSubmitScore.setEnabled(false);
            return;
        }

        for (Habit habit : habitList) {
            habitNames.add(habit.getName());
            habitNameToIdMap.put(habit.getName(), habit.getId()); // Store name to ID mapping
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);
    }

    private void submitScore() {
        if (spinnerSelectHabitForScore.getSelectedItem() == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedHabitName = spinnerSelectHabitForScore.getSelectedItem().toString();
        Integer habitIdFk = habitNameToIdMap.get(selectedHabitName);

        if (habitIdFk == null) {
            Toast.makeText(this, "Error: Could not find ID for selected habit.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Selected habit name '" + selectedHabitName + "' not found in map.");
            return;
        }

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

        // The insertScore method in HabitDbHelper already handles the timestamp.
        // The Score ID is auto-incremented by the database.
        long newRowId = dbHelper.insertScore(habitIdFk, selectedHabitName, scoreValue, explanation);

        if (newRowId != -1) {
            Toast.makeText(this, "Score submitted successfully!", Toast.LENGTH_SHORT).show();
            Log.i(TAG, "Score submitted. Habit: " + selectedHabitName + ", Score: " + scoreValue + ", Row ID: " + newRowId);
            // Clear fields
            spinnerSelectHabitForScore.setSelection(0); // Reset spinner if not empty
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            editTextScoreValue.requestFocus(); // Set focus back to score for quick re-entry
        } else {
            Toast.makeText(this, "Failed to submit score.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Failed to insert score into database.");
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}