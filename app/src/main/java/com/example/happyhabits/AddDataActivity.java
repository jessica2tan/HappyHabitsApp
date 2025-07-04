package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton; // Import ImageButton
import android.widget.LinearLayout; // Import LinearLayout
import android.widget.Spinner;
import android.widget.TextView; // For AI Response
import android.widget.ImageView; // For AI Agent Image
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
    private LinearLayout emojiScoreLayout; // For emoji input
    private ImageButton emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonViewData;
    private Button buttonEditHabit;
    private ImageView imageViewAiAgent;
    private TextView textViewAiResponse;


    private HabitDbHelper dbHelper;
    private List<Habit> habitList;
    private List<String> habitNamesForSpinner;

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;

    private int preselectedHabitId = -1;
    private Habit currentlySelectedHabitInSpinner = null;
    private int selectedEmojiScore = 0; // To store score from emoji selection

    // Define the specific habit name or ID that triggers the emoji UI
    private static final String HAPPY_LIFE_TRACKER_NAME = "Happy Life Tracker"; // Or use ID if more reliable
    private static final int HAPPY_LIFE_TRACKER_ID = 1; // Assuming it's ID 1

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);

        toolbar = findViewById(R.id.toolbar_add_data);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Habit Data");
        }

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1);
        }

        dbHelper = new HabitDbHelper(this);
        habitList = new ArrayList<>();
        habitNamesForSpinner = new ArrayList<>();

        spinnerSelectHabitForScore = findViewById(R.id.spinnerSelectHabitForScore);
        editTextScoreValue = findViewById(R.id.editTextScoreValue);
        emojiScoreLayout = findViewById(R.id.emoji_score_layout); // Initialize emoji layout
        emojiTear = findViewById(R.id.emojiTear);
        emojiFrown = findViewById(R.id.emojiFrown);
        emojiNeutral = findViewById(R.id.emojiNeutral);
        emojiSmile = findViewById(R.id.emojiSmile);
        emojiLaughing = findViewById(R.id.emojiLaughing);

        editTextScoreExplanation = findViewById(R.id.editTextScoreExplanation);
        buttonSubmitScore = findViewById(R.id.buttonSubmitScore);
        buttonViewData = findViewById(R.id.buttonViewData);
        buttonEditHabit = findViewById(R.id.buttonEditHabit);
        imageViewAiAgent = findViewById(R.id.imageViewAiAgent);
        textViewAiResponse = findViewById(R.id.textViewAiResponse);


        loadHabitsIntoSpinner();

        spinnerSelectHabitForScore.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < habitList.size()) {
                    currentlySelectedHabitInSpinner = habitList.get(position);
                    updateEditButtonVisibility();
                    updateScoreInputUI(); // Call method to switch UI
                } else {
                    currentlySelectedHabitInSpinner = null;
                    updateEditButtonVisibility();
                    updateScoreInputUI(); // Also update if invalid selection
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility();
                updateScoreInputUI(); // Update UI
            }
        });

        setupEmojiClickListeners(); // Setup listeners for emojis

        buttonSubmitScore.setOnClickListener(v -> submitScore());

        if (buttonViewData != null) {
            buttonViewData.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null) {
                    Intent vizIntent = new Intent(AddDataActivity.this, VizActivity.class);
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_NAME, currentlySelectedHabitInSpinner.getName());
                    vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(vizIntent);
                } else {
                    Toast.makeText(this, "Please select a habit to view its data.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) { // Assuming ID < 4 are non-editable
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(editIntent);
                } else {
                    Toast.makeText(AddDataActivity.this, "This habit cannot be edited or no habit selected.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_record_data);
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
                    Intent addHabitIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    startActivity(addHabitIntent);
                    return true;
                }
                return false;
            });
        }

        if (preselectedHabitId != -1) {
            for (Habit habit : habitList) {
                if (habit.getId() == preselectedHabitId) {
                    currentlySelectedHabitInSpinner = habit;
                    break;
                }
            }
        }
        updateEditButtonVisibility();
        updateScoreInputUI(); // Initial UI setup
    }

    private void updateEditButtonVisibility() {
        if (buttonEditHabit != null) {
            // Your existing logic for edit button visibility
            if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) { // Or some other condition
                buttonEditHabit.setVisibility(View.VISIBLE);
            } else {
                buttonEditHabit.setVisibility(View.GONE);
            }
        }
    }

    private void updateScoreInputUI() {
        if (currentlySelectedHabitInSpinner != null &&
                (currentlySelectedHabitInSpinner.getId() == HAPPY_LIFE_TRACKER_ID || // Check by ID
                        HAPPY_LIFE_TRACKER_NAME.equalsIgnoreCase(currentlySelectedHabitInSpinner.getName()))) { // Or by name
            editTextScoreValue.setVisibility(View.GONE);
            emojiScoreLayout.setVisibility(View.VISIBLE);
            editTextScoreValue.setText(""); // Clear text if switching
        } else {
            editTextScoreValue.setVisibility(View.VISIBLE);
            emojiScoreLayout.setVisibility(View.GONE);
            selectedEmojiScore = 0; // Reset emoji score if switching away
        }
    }

    private void setupEmojiClickListeners() {
        View.OnClickListener emojiListener = v -> {
            // Reset background tints or selection indicators for all emojis if needed
            // For simplicity, we'll just store the score
            if (v.getId() == R.id.emojiTear) {
                selectedEmojiScore = -2;
                Toast.makeText(this, "Selected: Tear (-2)", Toast.LENGTH_SHORT).show();
            } else if (v.getId() == R.id.emojiFrown) {
                selectedEmojiScore = -1;
                Toast.makeText(this, "Selected: Frown (-1)", Toast.LENGTH_SHORT).show();
            } else if (v.getId() == R.id.emojiNeutral) {
                selectedEmojiScore = 0;
                Toast.makeText(this, "Selected: Neutral (0)", Toast.LENGTH_SHORT).show();
            } else if (v.getId() == R.id.emojiSmile) {
                selectedEmojiScore = 1;
                Toast.makeText(this, "Selected: Smile (1)", Toast.LENGTH_SHORT).show();
            } else if (v.getId() == R.id.emojiLaughing) {
                selectedEmojiScore = 2;
                Toast.makeText(this, "Selected: Laughing (2)", Toast.LENGTH_SHORT).show();
            }
            // Optionally, provide visual feedback for selected emoji (e.g., change scale, border)
        };

        emojiTear.setOnClickListener(emojiListener);
        emojiFrown.setOnClickListener(emojiListener);
        emojiNeutral.setOnClickListener(emojiListener);
        emojiSmile.setOnClickListener(emojiListener);
        emojiLaughing.setOnClickListener(emojiListener);
    }


    private void loadHabitsIntoSpinner() {
        habitList = dbHelper.getAllHabits();
        habitNamesForSpinner.clear();
        currentlySelectedHabitInSpinner = null;

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            buttonSubmitScore.setEnabled(false);
            if (buttonViewData != null) buttonViewData.setEnabled(false);
            if (buttonEditHabit != null) buttonEditHabit.setVisibility(View.GONE);
            spinnerSelectHabitForScore.setEnabled(false);
            updateScoreInputUI(); // Ensure UI is correct even if no habits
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
                currentlySelectedHabitInSpinner = habit;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        if (!habitList.isEmpty()) {
            spinnerSelectHabitForScore.setSelection(selectionIndex);
            if (currentlySelectedHabitInSpinner == null && selectionIndex == 0) {
                currentlySelectedHabitInSpinner = habitList.get(0);
            }
        }
        updateEditButtonVisibility();
        updateScoreInputUI(); // Update UI after loading spinner
    }

    private void submitScore() {
        if (currentlySelectedHabitInSpinner == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }
        int habitIdFk = currentlySelectedHabitInSpinner.getId();
        String habitName = currentlySelectedHabitInSpinner.getName();
        int scoreValue;

        // Determine which input method is visible
        if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
            scoreValue = selectedEmojiScore;
            // You might want to add a check here to ensure an emoji was actually selected
            // For now, it defaults to `selectedEmojiScore` which is 0 initially.
            Log.d(TAG, "Submitting score from Emoji: " + scoreValue);
        } else {
            String scoreString = editTextScoreValue.getText().toString().trim();
            if (scoreString.isEmpty()) {
                editTextScoreValue.setError("Score cannot be empty.");
                Toast.makeText(this, "Please enter a score.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                scoreValue = Integer.parseInt(scoreString);
            } catch (NumberFormatException e) {
                editTextScoreValue.setError("Invalid score format.");
                Toast.makeText(this, "Please enter a valid number for the score.", Toast.LENGTH_SHORT).show();
                return;
            }
            Log.d(TAG, "Submitting score from EditText: " + scoreValue);
        }

        String explanation = editTextScoreExplanation.getText().toString().trim();
        long newRowId = dbHelper.insertScore(habitIdFk, habitName, scoreValue, explanation);

        if (newRowId != -1) {
            Toast.makeText(this, "Score of " + scoreValue + " for '" + habitName + "' submitted!", Toast.LENGTH_LONG).show();
            // Clear inputs
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            selectedEmojiScore = 0; // Reset if needed
            // Optionally, reset emoji visual selection state if you implement one
        } else {
            Toast.makeText(this, "Error submitting score.", Toast.LENGTH_SHORT).show();
        }
    }
}