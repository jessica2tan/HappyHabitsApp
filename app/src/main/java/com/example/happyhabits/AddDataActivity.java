package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem; // <<--- ADD THIS IMPORT
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
// import android.widget.ImageView; // ImageView is within FrameLayout, not directly a class member
import android.widget.Toast;

import androidx.annotation.NonNull; // <<--- ADD THIS IMPORT
import androidx.appcompat.app.ActionBarDrawerToggle; // <<--- ADD THIS IMPORT
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat; // <<--- ADD THIS IMPORT
import androidx.drawerlayout.widget.DrawerLayout; // <<--- ADD THIS IMPORT
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.happyhabits.ai.HabitAnalyzerAgent;
import com.example.happyhabits.ai.AnalysisResult;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView; // <<--- ADD THIS IMPORT

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity";
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";

    // Drawer Layout components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    // Toolbar is already declared

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private LinearLayout emojiScoreLayout;
    private ImageButton emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonViewData;
    private Button buttonEditHabit;
    private FrameLayout aiAgentContainer;
    private TextView textViewAiResponse;
    private TextView textViewTapToAnalyze;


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
    private static final float SELECTED_SCALE = 1.2f;
    private static final float NORMAL_SCALE = 1.0f;
    private static final long SCALE_DURATION = 150;

    // AI Agent and ViewModel
    private HabitAnalyzerAgent habitAnalyzerAgent;
    private AddDataViewModel addDataViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);

        // Initialize Toolbar
        toolbar = findViewById(R.id.toolbar_add_data);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Habit Data");
            // Enable the Up button (hamburger icon for drawer)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }

        // Initialize DrawerLayout and NavigationView
        drawerLayout = findViewById(R.id.drawer_add_data);
        navigationView = findViewById(R.id.nav_view_for_add_data);

        // Setup ActionBarDrawerToggle
        // Ensure you have these string resources in your strings.xml:
        // <string name="nav_open">Open navigation drawer</string>
        // <string name="nav_close">Close navigation drawer</string>
        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar, // Pass the toolbar here
                R.string.nav_open, // Or use a default string if you don't have this
                R.string.nav_close  // Or use a default string
        );

        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState(); // This displays the hamburger icon
        drawerToggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));

        navigationView.setNavigationItemSelectedListener(menuItem -> {
            Intent intent = null;
            int itemId = menuItem.getItemId();
            boolean finishCurrent = false; // Flag to finish current activity

            // Standard navigation drawer items
            if (itemId == R.id.nav_home) {
                intent = new Intent(this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                finishCurrent = true;
            } else if (itemId == R.id.nav_tutorial) {
                intent = new Intent(this, TrainingActivity1.class);
                // No need to finish current if just opening tutorial
            } else if (itemId == R.id.nav_halo_chat) { // Assuming this ID exists
                intent = new Intent(this, AIConvActivity.class);
                // No need to finish current
            } else if (itemId == R.id.nav_add_score) {
                // Current activity, just close the drawer
                Log.d(TAG, "Drawer: Add Score selected (already here).");
            } else if (itemId == R.id.nav_add_habit) {
                intent = new Intent(this, AddHabitActivity.class);
                // No need to finish current
            } else if (itemId == R.id.nav_reminders_pi) {
                intent = new Intent(this, RemindandPIActivity.class);
                // No need to finish current
            } else if (itemId == R.id.nav_edit_data) { // For "Edit Habit Score"
                intent = new Intent(this, EditDataActivity.class);
                // No need to finish current
            }
            // Add any other menu items you might have

            if (intent != null) {
                startActivity(intent);
                if (finishCurrent) {
                    finish();
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START); // Close the drawer
            return true;
        });

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1);
        }

        dbHelper = new HabitDbHelper(this);
        habitList = new ArrayList<>();
        habitNamesForSpinner = new ArrayList<>();

        habitAnalyzerAgent = new HabitAnalyzerAgent(this);
        addDataViewModel = new ViewModelProvider(this).get(AddDataViewModel.class);
        addDataViewModel.setHabitAnalyzerAgent(habitAnalyzerAgent);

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
        aiAgentContainer = findViewById(R.id.aiAgentContainer);
        textViewAiResponse = findViewById(R.id.textViewAiResponse);
        textViewTapToAnalyze = findViewById(R.id.textViewTapToAnalyze);
        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data);

        emojiButtons = Arrays.asList(emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing);

        loadHabitsIntoSpinner();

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
                textViewAiResponse.setVisibility(View.GONE);
                textViewAiResponse.setText("AI Response will appear here...");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility();
                updateScoreInputUI();
                textViewAiResponse.setVisibility(View.GONE);
                textViewAiResponse.setText("AI Response will appear here...");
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
                    Log.e(TAG, "Error starting VizActivity", e); // Log the exception
                    Toast.makeText(AddDataActivity.this, "Error viewing data.", Toast.LENGTH_SHORT).show();
                    // Consider not re-throwing RuntimeException in production unless it's a fatal error
                    // throw new RuntimeException(e);
                }
            });
        }

        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) { // Assuming ID >= 4 are editable
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    startActivity(editIntent);
                } else {
                    Toast.makeText(AddDataActivity.this, "This habit cannot be edited or no habit selected.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (aiAgentContainer != null) {
            aiAgentContainer.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null) {
                    textViewAiResponse.setVisibility(View.VISIBLE);
                    textViewAiResponse.setText("Analyzing... please wait.");
                    if(textViewTapToAnalyze != null) textViewTapToAnalyze.setVisibility(View.GONE);
                    addDataViewModel.analyzeHabit((int) currentlySelectedHabitInSpinner.getId(), currentlySelectedHabitInSpinner.getName());
                } else {
                    Toast.makeText(this, "Please select a habit to analyze.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        addDataViewModel.getAnalysisResultLiveData().observe(this, analysisResult -> {
            if (analysisResult != null) {
                textViewAiResponse.setVisibility(View.VISIBLE);
                if (analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                    textViewAiResponse.setText(analysisResult.getInsights());
                } else if (analysisResult.getError() != null) {
                    textViewAiResponse.setText("Error: " + analysisResult.getError());
                } else {
                    textViewAiResponse.setText("Analysis complete. No specific insights found or an unknown error occurred.");
                }
                if(textViewTapToAnalyze != null && (analysisResult.getError() != null || analysisResult.getInsights() == null)) {
                    textViewTapToAnalyze.setVisibility(View.VISIBLE);
                }
            }
        });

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
                    // Decide if you want to finish AddDataActivity here. If navigating from drawer does the same,
                    // you might not need to finish if the drawer item also navigates to AddHabitActivity.
                    // However, if the bottom nav is a primary way to switch sections, starting new is fine.
                    return true;
                }
                return false;
            });
        }
    }

    // This is important to handle the drawer toggle clicks and other action bar item clicks
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Pass the event to ActionBarDrawerToggle,
        // if it returns true, then it has handled the app icon touch event
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        // Handle other action bar items if any
        return super.onOptionsItemSelected(item);
    }

    // Handle the back button to close the drawer if it's open
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void updateEditButtonVisibility() {
        if (buttonEditHabit != null) {
            if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= 4) { // Assuming ID >= 4 are editable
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
            selectedEmojiScore = null;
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
            animateScale(button, SELECTED_SCALE, SCALE_DURATION);
        });
    }

    private void animateScale(View view, float scale, long duration) {
        if (view == null) return;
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
        habitList = dbHelper.getAllHabits(); // Consider background thread for DB access
        habitNamesForSpinner.clear();

        boolean isHabitListEmpty = habitList.isEmpty();
        buttonSubmitScore.setEnabled(!isHabitListEmpty);
        if (buttonViewData != null) buttonViewData.setEnabled(!isHabitListEmpty);
        spinnerSelectHabitForScore.setEnabled(!isHabitListEmpty);
        if (aiAgentContainer != null) aiAgentContainer.setEnabled(!isHabitListEmpty);


        if (isHabitListEmpty) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            if (buttonEditHabit != null) buttonEditHabit.setVisibility(View.GONE);
            currentlySelectedHabitInSpinner = null;
        } else {
            int selectionIndex = 0;
            Habit tempPreselectedHabit = null;

            for (int i = 0; i < habitList.size(); i++) {
                Habit habit = habitList.get(i);
                habitNamesForSpinner.add(habit.getName());
                if (preselectedHabitId != -1 && habit.getId() == preselectedHabitId) {
                    selectionIndex = i;
                    tempPreselectedHabit = habit;
                }
            }

            if (tempPreselectedHabit != null) {
                currentlySelectedHabitInSpinner = tempPreselectedHabit;
                spinnerSelectHabitForScore.setSelection(selectionIndex);
            } else {
                spinnerSelectHabitForScore.setSelection(0);
                currentlySelectedHabitInSpinner = habitList.get(0);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        // Call these after adapter is set and initial selection is made
        updateEditButtonVisibility();
        updateScoreInputUI();
    }

    private void submitScore() {
        if (currentlySelectedHabitInSpinner == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }
        int habitIdFk = (int)currentlySelectedHabitInSpinner.getId();
        String habitName = currentlySelectedHabitInSpinner.getName();
        int scoreToSubmit;

        if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
            if (selectedEmojiScore == null) {
                Toast.makeText(this, "Please select an emoji score.", Toast.LENGTH_SHORT).show();
                return;
            }
            scoreToSubmit = selectedEmojiScore;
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
        }

        String explanation = editTextScoreExplanation.getText().toString().trim();
        long newRowId = dbHelper.insertScore(habitIdFk, habitName, scoreToSubmit, explanation); // Consider background thread

        if (newRowId != -1) {
            Toast.makeText(this, "Score of " + scoreToSubmit + " for '" + habitName + "' submitted!", Toast.LENGTH_LONG).show();
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
                selectedEmojiScore = null;
                resetEmojiScales();
            }
            if (textViewAiResponse.getVisibility() == View.VISIBLE) {
                textViewAiResponse.setText("Score submitted. Tap AI agent to re-analyze with new data.");
                if(textViewTapToAnalyze != null) textViewTapToAnalyze.setVisibility(View.VISIBLE);
            }
        } else {
            Toast.makeText(this, "Error submitting score.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- AddDataViewModel ---
    // It's generally better to have ViewModels in their own .java files.
    public static class AddDataViewModel extends ViewModel {
        private HabitAnalyzerAgent habitAnalyzerAgent;
        private final MutableLiveData<AnalysisResult> analysisResultLiveData = new MutableLiveData<>();

        public void setHabitAnalyzerAgent(HabitAnalyzerAgent agent) {
            this.habitAnalyzerAgent = agent;
        }

        public MutableLiveData<AnalysisResult> getAnalysisResultLiveData() {
            return analysisResultLiveData;
        }

        public void analyzeHabit(Integer habitId, String habitName) {
            if (habitAnalyzerAgent == null) {
                analysisResultLiveData.postValue(new AnalysisResult(false, null, "AI Agent not initialized."));
                return;
            }

            // To call a suspend function from Java, you'd typically need a bridge
            // or use Kotlin coroutines if your ViewModel was in Kotlin.
            // Assuming your HabitAnalyzerAgent has a Java-friendly blocking wrapper for now:
            new Thread(() -> {
                try {
                    // Replace this with the actual call to your agent.
                    // If analyzeHabitScores is a suspend function, you need a way to call it from Java.
                    // This could be a blocking wrapper or a version that takes a callback.
                    // Example: AnalysisResult result = habitAnalyzerAgent.analyzeHabitScoresBlocking(habitId, habitName);
                    // For now, let's assume such a method exists or you handle it within the agent.
                    AnalysisResult result = habitAnalyzerAgent.analyzeHabitScoresBlocking(habitId, habitName); // YOU'LL NEED TO CREATE THIS BLOCKING WRAPPER in HabitAnalyzerAgent
                    analysisResultLiveData.postValue(result);
                } catch (Exception e) {
                    Log.e(TAG, "Error analyzing habit in ViewModel: " + e.getMessage(), e);
                    analysisResultLiveData.postValue(new AnalysisResult(false, null, "Error during analysis: " + e.getMessage()));
                }
            }).start();
        }
    }
}
