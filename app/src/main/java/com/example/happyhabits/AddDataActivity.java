package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity";
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private LinearLayout emojiScoreLayout;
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
    private Integer selectedEmojiScore = null;
    private static final String HAPPY_LIFE_TRACKER_NAME = "Happy Life Tracker";
    private static final int HAPPY_LIFE_TRACKER_ID = 1;
    private List<ImageButton> emojiButtons;
    private static final float SELECTED_SCALE = 1.2f; // Scale-up by 20% when selected
    private static final float NORMAL_SCALE = 1.0f;   // Normal scale
    private static final long SCALE_DURATION = 150; // Animation duration in ms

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

        // Initialize Views
        spinnerSelectHabitForScore = findViewById(R.id.spinnerSelectHabitForScore);
        editTextScoreValue = findViewById(R.id.editTextScoreValue);
        emojiScoreLayout = findViewById(R.id.emoji_score_layout);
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
        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data); // Initialize here

        // Group emoji buttons
        emojiButtons = Arrays.asList(emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing);

        loadHabitsIntoSpinner(); // This will also call updateScoreInputUI and updateEditButtonVisibility

        spinnerSelectHabitForScore.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < habitList.size()) {
                    currentlySelectedHabitInSpinner = habitList.get(position);
                } else {
                    currentlySelectedHabitInSpinner = null;
                }
                updateEditButtonVisibility();
                updateScoreInputUI();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility();
                updateScoreInputUI();
            }
        });

        setupAllEmojiClickListeners();

        buttonSubmitScore.setOnClickListener(v -> submitScore());

        if (buttonViewData != null) {
            buttonViewData.setOnClickListener(v -> {
                try {
                    if (currentlySelectedHabitInSpinner != null) {
                        Intent vizIntent = new Intent(AddDataActivity.this, VizActivity.class);
                        vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_NAME, currentlySelectedHabitInSpinner.getName());
                        vizIntent.putExtra(VizActivity.EXTRA_SELECTED_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                        startActivity(vizIntent);
                    } else {
                        Toast.makeText(this, "Please select a habit to view its data.", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) {
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(editIntent);
                } else {
                    Toast.makeText(AddDataActivity.this, "This habit cannot be edited or no habit selected.", Toast.LENGTH_SHORT).show();
                }
            });
        }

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

    private void updateScoreInputUI() {
        if (currentlySelectedHabitInSpinner != null &&
                (currentlySelectedHabitInSpinner.getId() == HAPPY_LIFE_TRACKER_ID ||
                        HAPPY_LIFE_TRACKER_NAME.equalsIgnoreCase(currentlySelectedHabitInSpinner.getName()))) {
            editTextScoreValue.setVisibility(View.GONE);
            emojiScoreLayout.setVisibility(View.VISIBLE);
            editTextScoreValue.setText("");
            if(selectedEmojiScore == null) {
                resetEmojiScales();
            }
        } else {
            editTextScoreValue.setVisibility(View.VISIBLE);
            emojiScoreLayout.setVisibility(View.GONE);
            selectedEmojiScore = null; // Reset emoji score when switching away from emoji UI
            resetEmojiScales();
        }
    }

    private void setupAllEmojiClickListeners() {
        setupIndividualEmojiClickListener(emojiTear, -2);
        setupIndividualEmojiClickListener(emojiFrown, -1);
        setupIndividualEmojiClickListener(emojiNeutral, 0);
        setupIndividualEmojiClickListener(emojiSmile, 1);
        setupIndividualEmojiClickListener(emojiLaughing, 2);
    }

    private void setupIndividualEmojiClickListener(ImageButton button, final int scoreValue) {
        if (button == null) return;
        button.setOnClickListener(v -> {
            Log.d(TAG, "Emoji clicked: " + button.getContentDescription() + ", Score: " + scoreValue);
            selectedEmojiScore = scoreValue;

            for (ImageButton eb : emojiButtons) {
                if (eb != null) animateScale(eb, NORMAL_SCALE, SCALE_DURATION);
            }
            // Scale up the clicked button
            animateScale(button, SELECTED_SCALE, SCALE_DURATION);
            Toast.makeText(this, "Selected: " + scoreValue, Toast.LENGTH_SHORT).show();

        });
    }

    private void animateScale(View view, float scale, long duration) {
        if (view == null) return; // Defensive check
        view.animate()
                .scaleX(scale)
                .scaleY(scale)
                .setDuration(duration)
                .start();
    }

    private void resetEmojiScales() {
        Log.d(TAG, "Resetting emoji scales");
        for (ImageButton eb : emojiButtons) {
            if (eb != null) {
                animateScale(eb, NORMAL_SCALE, 0);
            }
        }
    }


    private void loadHabitsIntoSpinner() {
        habitList = dbHelper.getAllHabits();
        habitNamesForSpinner.clear();

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            buttonSubmitScore.setEnabled(false);
            if (buttonViewData != null) buttonViewData.setEnabled(false);
            if (buttonEditHabit != null) buttonEditHabit.setVisibility(View.GONE);
            spinnerSelectHabitForScore.setEnabled(false);
        } else {
            buttonSubmitScore.setEnabled(true);
            if (buttonViewData != null) buttonViewData.setEnabled(true);
            spinnerSelectHabitForScore.setEnabled(true);
        }

        int selectionIndex = 0;
        Habit tempPreselectedHabit = null;

        for (int i = 0; i < habitList.size(); i++) {
            Habit habit = habitList.get(i);
            habitNamesForSpinner.add(habit.getName());
            if (preselectedHabitId != -1 && habit.getId() == preselectedHabitId) {
                selectionIndex = i;
                tempPreselectedHabit = habit; // Store the found habit
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        if (!habitList.isEmpty()) {
            if (tempPreselectedHabit != null) {
                currentlySelectedHabitInSpinner = tempPreselectedHabit; // Assign the preselected habit
                spinnerSelectHabitForScore.setSelection(selectionIndex);
            } else if (!habitList.isEmpty()){ // Default to first item if no preselection or preselection not found
                spinnerSelectHabitForScore.setSelection(0);
                currentlySelectedHabitInSpinner = habitList.get(0);
            }
        } else {
            currentlySelectedHabitInSpinner = null; // No habits, so nothing is selected
        }

        // Update UI based on the (potentially preselected) spinner item
        updateEditButtonVisibility();
        updateScoreInputUI();
    }

    private void submitScore() {
        if (currentlySelectedHabitInSpinner == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }
        int habitIdFk = currentlySelectedHabitInSpinner.getId();
        String habitName = currentlySelectedHabitInSpinner.getName();
        int scoreToSubmit;

        if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
            if (selectedEmojiScore == null) {
                Toast.makeText(this, "Please select an emoji score.", Toast.LENGTH_SHORT).show();
                return;
            }
            scoreToSubmit = selectedEmojiScore;
            Log.d(TAG, "Submitting score from Emoji: " + scoreToSubmit);
        } else {
            String scoreString = editTextScoreValue.getText().toString().trim();
            if (scoreString.isEmpty()) {
                editTextScoreValue.setError("Score cannot be empty.");
                Toast.makeText(this, "Please enter a score.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                scoreToSubmit = Integer.parseInt(scoreString);
            } catch (NumberFormatException e) {
                editTextScoreValue.setError("Invalid score format.");
                Toast.makeText(this, "Please enter a valid number for the score.", Toast.LENGTH_SHORT).show();
                return;
            }
            Log.d(TAG, "Submitting score from EditText: " + scoreToSubmit);
        }

        String explanation = editTextScoreExplanation.getText().toString().trim();
        long newRowId = dbHelper.insertScore(habitIdFk, habitName, scoreToSubmit, explanation);
        boolean success = newRowId != -1;

        if (success) {
            Toast.makeText(this, "Score of " + scoreToSubmit + " for '" + habitName + "' submitted!", Toast.LENGTH_LONG).show();
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
                selectedEmojiScore = null;
                resetEmojiScales();
            }
        } else {
            Toast.makeText(this, "Error submitting score.", Toast.LENGTH_SHORT).show();
        }
    }
}
