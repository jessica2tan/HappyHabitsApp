package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask; // Import AsyncTask
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.happyhabits.ai.HabitAnalyzerAgent;
import com.example.happyhabits.ai.AnalysisResult;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.lang.ref.WeakReference; // Import WeakReference
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity_DEBUG";
    public static final String EXTRA_SELECTED_HABIT_ID = "com.example.happyhabits.SELECTED_HABIT_ID";

    // Drawer Layout components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private LinearLayout emojiScoreLayout;
    private ImageButton emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonViewData;
    private Button buttonEditHabit; // Reference to the Edit Habit button
    private FrameLayout aiAgentContainer;
    private TextView textViewAiResponse;
    private TextView textViewTapToAnalyze;

    private HabitDbHelper dbHelper;
    private List<Habit> habitList = new ArrayList<>();
    private ArrayAdapter<String> habitSpinnerAdapter;
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;

    private long preselectedHabitId = -1L;
    private Habit currentlySelectedHabitInSpinner = null;
    private Integer selectedEmojiScore = null;
    private static final String HAPPY_LIFE_TRACKER_NAME = "Happy Life Tracker";
    private static final int HAPPY_LIFE_TRACKER_ID = 1;
    private List<ImageButton> emojiButtons;
    private static final float SELECTED_SCALE = 1.2f;
    private static final float NORMAL_SCALE = 1.0f;
    private static final long SCALE_DURATION = 150;

    private HabitAnalyzerAgent habitAnalyzerAgent;
    private AddDataViewModel addDataViewModel;

    // --- Constant for Edit Habit logic ---
    private static final int MIN_EDITABLE_HABIT_ID = 4; // Habits with ID < 4 are not editable


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);
        Log.d(TAG, "onCreate: Activity started");

        toolbar = findViewById(R.id.toolbar_add_data);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Habit Data");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }

        drawerLayout = findViewById(R.id.drawer_add_data);
        navigationView = findViewById(R.id.nav_view_for_add_data);
        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        if (drawerToggle.getDrawerArrowDrawable() != null) {
            drawerToggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white, getTheme()));
        }

        navigationView.setNavigationItemSelectedListener(menuItem -> {
            Intent navIntent = null;
            int itemId = menuItem.getItemId();
            boolean finishCurrent = false;

            if (itemId == R.id.nav_home) {
                navIntent = new Intent(this, HomeActivity.class);
                navIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                finishCurrent = true;
            } else if (itemId == R.id.nav_tutorial) {
                navIntent = new Intent(this, TrainingActivity1.class);
            } else if (itemId == R.id.nav_halo_chat) {
                navIntent = new Intent(this, AIConvActivity.class);
            } else if (itemId == R.id.nav_add_score) {
                Log.d(TAG, "Drawer: Add Score selected (already here).");
            } else if (itemId == R.id.nav_add_habit) {
                navIntent = new Intent(this, AddHabitActivity.class);
            } else if (itemId == R.id.nav_reminders_pi) {
                navIntent = new Intent(this, RemindandPIActivity.class);
            } else if (itemId == R.id.nav_edit_data) {
                navIntent = new Intent(this, EditDataActivity.class);
            }

            if (navIntent != null) {
                startActivity(navIntent);
                if (finishCurrent) {
                    finish();
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getLongExtra(EXTRA_SELECTED_HABIT_ID, -1L);
            Log.d(TAG, "Received preselectedHabitId: " + preselectedHabitId);
        } else {
            Log.d(TAG, "No preselectedHabitId found in intent.");
        }

        dbHelper = new HabitDbHelper(this);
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
        buttonEditHabit = findViewById(R.id.buttonEditHabit); // Initialized
        aiAgentContainer = findViewById(R.id.aiAgentContainer);
        textViewAiResponse = findViewById(R.id.textViewAiResponse);
        textViewTapToAnalyze = findViewById(R.id.textViewTapToAnalyze);
        bottomNavigationView = findViewById(R.id.bottom_navigation_add_data);

        emojiButtons = Arrays.asList(emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing);

        habitSpinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<String>());
        habitSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(habitSpinnerAdapter);

        new LoadHabitsTask(this).execute();

        spinnerSelectHabitForScore.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "Spinner onItemSelected: position=" + position);
                if (position >= 0 && position < habitList.size()) {
                    currentlySelectedHabitInSpinner = habitList.get(position);
                    Log.d(TAG, "Selected habit from spinner: " + currentlySelectedHabitInSpinner.getName() + " (ID: " + currentlySelectedHabitInSpinner.getId() + ")");
                } else {
                    currentlySelectedHabitInSpinner = null;
                    Log.w(TAG, "No habit selected or invalid position: " + position);
                }
                updateEditButtonVisibility(); // Call this to update button based on selection
                updateScoreInputUI();
                if (textViewAiResponse != null) {
                    textViewAiResponse.setVisibility(View.GONE);
                    textViewAiResponse.setText("AI Response will appear here...");
                }
                if (textViewTapToAnalyze != null) {
                    textViewTapToAnalyze.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.d(TAG, "Spinner onNothingSelected");
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility(); // Call this to hide button
                updateScoreInputUI();
                if (textViewAiResponse != null) {
                    textViewAiResponse.setVisibility(View.GONE);
                    textViewAiResponse.setText("AI Response will appear here...");
                }
                if (textViewTapToAnalyze != null) {
                    textViewTapToAnalyze.setVisibility(View.VISIBLE);
                }
            }
        });

        setupAllEmojiClickListeners();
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

        // --- Setup OnClickListener for buttonEditHabit ---
        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= MIN_EDITABLE_HABIT_ID) {
                    Log.d(TAG, "Edit Habit button clicked for: " + currentlySelectedHabitInSpinner.getName());
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);

                    // Pass data to AddHabitActivity for editing
                    editIntent.putExtra(AddHabitActivity.EXTRA_IS_EDIT_MODE, true);
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_NAME, currentlySelectedHabitInSpinner.getName());
                    // Make sure your Habit model has getDescription() and getType() or similar
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_DESCRIPTION, currentlySelectedHabitInSpinner.getDescription());
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_TYPE, currentlySelectedHabitInSpinner.getGoal());
                    // Add other habit details if needed (e.g., color, frequency)

                    startActivity(editIntent);
                } else {
                    Log.w(TAG, "Edit Habit button clicked, but selected habit is not editable or no habit selected.");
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
            if (analysisResult != null && textViewAiResponse != null) {
                textViewAiResponse.setVisibility(View.VISIBLE);
                if (analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                    textViewAiResponse.setText(analysisResult.getInsights());
                } else if (analysisResult.getError() != null) {
                    textViewAiResponse.setText("Error: " + analysisResult.getError());
                } else {
                    textViewAiResponse.setText("Analysis complete. No specific insights found or an unknown error occurred.");
                }
                if(textViewTapToAnalyze != null && (analysisResult.getError() != null || (analysisResult.getInsights() == null && !analysisResult.getSuccess()))) {
                    textViewTapToAnalyze.setVisibility(View.VISIBLE);
                } else if (textViewTapToAnalyze != null && analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                    textViewTapToAnalyze.setVisibility(View.GONE);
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
                    // If going to AddHabitActivity from here, it's for adding a *new* habit,
                    // so no edit mode extras are passed.
                    startActivity(addHabitIntent);
                    return true;
                }
                return false;
            });
        }
        Log.d(TAG, "onCreate: Setup complete.");
    }





    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    // --- Method to control Edit Habit button visibility ---
    private void updateEditButtonVisibility() {
        if (buttonEditHabit != null) {
            if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= MIN_EDITABLE_HABIT_ID) {
                buttonEditHabit.setVisibility(View.VISIBLE);
            } else {
                buttonEditHabit.setVisibility(View.GONE);
            }
        }
    }

    private void updateScoreInputUI() {
        if (emojiScoreLayout == null || editTextScoreValue == null) return;

        boolean isHappyLifeTracker = currentlySelectedHabitInSpinner != null &&
                (currentlySelectedHabitInSpinner.getId() == HAPPY_LIFE_TRACKER_ID ||
                        HAPPY_LIFE_TRACKER_NAME.equalsIgnoreCase(currentlySelectedHabitInSpinner.getName()));

        editTextScoreValue.setVisibility(isHappyLifeTracker ? View.GONE : View.VISIBLE);
        emojiScoreLayout.setVisibility(isHappyLifeTracker ? View.VISIBLE : View.GONE);

        if (isHappyLifeTracker) {
            editTextScoreValue.setText("");
            if(selectedEmojiScore == null) {
                resetEmojiScales();
            }
        } else {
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
                if (eb != null) animateScale(eb, eb == button ? SELECTED_SCALE : NORMAL_SCALE, SCALE_DURATION);
            }
        });
    }

    private void animateScale(View view, float scale, long duration) {
        if (view == null) return;
        view.animate().scaleX(scale).scaleY(scale).setDuration(duration).start();
    }

    private void resetEmojiScales() {
        Log.d(TAG, "Resetting emoji scales");
        for (ImageButton eb : emojiButtons) {
            if (eb != null) {
                animateScale(eb, NORMAL_SCALE, 0);
            }
        }
    }

    private static class LoadHabitsTask extends AsyncTask<Void, Void, List<Habit>> {
        private final WeakReference<AddDataActivity> activityReference;

        LoadHabitsTask(AddDataActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            AddDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.w(TAG, "LoadHabitsTask: Activity/dbHelper null or activity finishing.");
                return new ArrayList<>();
            }
            try {
                Log.d(TAG, "LoadHabitsTask: Fetching all habits from DB.");
                return activity.dbHelper.getAllHabits();
            } catch (Exception e) {
                Log.e(TAG, "LoadHabitsTask: Error fetching habits.", e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> loadedHabits) {
            AddDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.w(TAG, "LoadHabitsTask: Activity null or finishing in onPostExecute.");
                return;
            }

            activity.habitList.clear();
            List<String> habitNamesForSpinner = new ArrayList<>();

            boolean isHabitListEmpty = loadedHabits == null || loadedHabits.isEmpty();
            activity.buttonSubmitScore.setEnabled(!isHabitListEmpty);
            if (activity.buttonViewData != null) activity.buttonViewData.setEnabled(!isHabitListEmpty);
            activity.spinnerSelectHabitForScore.setEnabled(!isHabitListEmpty);
            if (activity.aiAgentContainer != null) activity.aiAgentContainer.setEnabled(!isHabitListEmpty);


            if (isHabitListEmpty) {
                Log.w(TAG, "LoadHabitsTask: No habits found or loaded from DB.");
                Toast.makeText(activity, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
                activity.habitSpinnerAdapter.clear();
                activity.habitSpinnerAdapter.notifyDataSetChanged();
                activity.currentlySelectedHabitInSpinner = null;
                // No need to explicitly call activity.buttonEditHabit.setVisibility(View.GONE);
                // as updateEditButtonVisibility will handle it below.
            } else {
                Log.d(TAG, "LoadHabitsTask: Habits loaded. Count: " + loadedHabits.size());
                activity.habitList.addAll(loadedHabits);
                for (Habit habit : activity.habitList) {
                    habitNamesForSpinner.add(habit.getName());
                }

                activity.habitSpinnerAdapter.clear();
                activity.habitSpinnerAdapter.addAll(habitNamesForSpinner);
                activity.habitSpinnerAdapter.notifyDataSetChanged();

                int selectionIndex = 0;
                if (activity.preselectedHabitId != -1L) {
                    for (int i = 0; i < activity.habitList.size(); i++) {
                        if (activity.habitList.get(i).getId() == activity.preselectedHabitId) {
                            selectionIndex = i;
                            Log.d(TAG, "LoadHabitsTask: Found preselected habit '" + activity.habitList.get(i).getName() + "' at index " + i);
                            break;
                        }
                    }
                } else {
                    Log.d(TAG, "LoadHabitsTask: No preselectedHabitId, defaulting to index 0.");
                }

                if (selectionIndex < activity.habitSpinnerAdapter.getCount()) {
                    activity.spinnerSelectHabitForScore.setSelection(selectionIndex, true);
                } else if (!activity.habitList.isEmpty()){
                    activity.spinnerSelectHabitForScore.setSelection(0, true);
                    Log.w(TAG, "LoadHabitsTask: Preselected ID " + activity.preselectedHabitId + " not found, defaulting to first habit.");
                } else {
                    Log.w(TAG, "LoadHabitsTask: Spinner is empty after loading, cannot set selection.");
                    activity.currentlySelectedHabitInSpinner = null;
                }
            }
            // This will set the currentlySelectedHabitInSpinner via onItemSelected (if selection was made)
            // and then update the button visibility.
            activity.updateEditButtonVisibility(); // Crucial call after habits loaded and spinner set
            activity.updateScoreInputUI();
        }
    }


    private void submitScore() {
        if (currentlySelectedHabitInSpinner == null) {
            Toast.makeText(this, "Please select a habit.", Toast.LENGTH_SHORT).show();
            return;
        }
        int habitIdFk = (int) currentlySelectedHabitInSpinner.getId();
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
        long newRowId = dbHelper.insertScore(habitIdFk, habitName, scoreToSubmit, explanation);

        if (newRowId != -1) {
            Toast.makeText(this, "Score of " + scoreToSubmit + " for '" + habitName + "' submitted!", Toast.LENGTH_LONG).show();
            editTextScoreValue.setText("");
            editTextScoreExplanation.setText("");
            if (emojiScoreLayout.getVisibility() == View.VISIBLE) {
                selectedEmojiScore = null;
                resetEmojiScales();
            }
            if (textViewAiResponse != null && textViewAiResponse.getVisibility() == View.VISIBLE) {
                textViewAiResponse.setText("Score submitted. Tap AI agent to re-analyze with new data.");
                if(textViewTapToAnalyze != null) textViewTapToAnalyze.setVisibility(View.VISIBLE);
            }
        } else {
            Toast.makeText(this, "Error submitting score.", Toast.LENGTH_SHORT).show();
        }
    }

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

            new Thread(() -> {
                try {
                    AnalysisResult result = habitAnalyzerAgent.analyzeHabitScoresBlocking(habitId, habitName);
                    analysisResultLiveData.postValue(result);
                } catch (Exception e) {
                    Log.e(TAG, "Error analyzing habit in ViewModel: " + e.getMessage(), e);
                    analysisResultLiveData.postValue(new AnalysisResult(false, null, "Error during analysis: " + e.getMessage()));
                }
            }).start();
        }
    }
}
