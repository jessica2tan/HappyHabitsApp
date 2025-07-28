/*
                                 HAPPY HABITS!!
                                ================
by Jessica Tan and Stephen Newcomb
July 29th, 2025
CSCI 5211
PLEASE NOTE: This app was created on Android Studio Narwhal | 2025.1.1 Patch 1
             We've noticed you're running Meerkat, and this app may not run on
             older versions of Android Studio

 */

package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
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

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.happyhabits.ai.HabitAnalyzerAgent;
import com.example.happyhabits.ai.AnalysisResult;
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.nitish.typewriterview.TypeWriterView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddDataActivity extends AppCompatActivity {

    private static final String TAG = "AddDataActivity_DEBUG";
    public static final String EXTRA_SELECTED_HABIT_ID = "com.example.happyhabits.SELECTED_HABIT_ID";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private Toolbar toolbar;

    private BottomAppBar bottomAppBar;
    private BottomNavigationView bottomNavViewInBar;
    private FloatingActionButton fabAddData;

    private Spinner spinnerSelectHabitForScore;
    private EditText editTextScoreValue;
    private LinearLayout emojiScoreLayout;
    private ImageButton emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing;
    private EditText editTextScoreExplanation;
    private Button buttonSubmitScore;
    private Button buttonViewData;
    private Button buttonEditHabit;
    private FrameLayout aiAgentContainer;
    private TypeWriterView textViewAiResponse;
    private TextView textViewTapToAnalyze;


    private HabitDbHelper dbHelper;
    private List<Habit> habitList = new ArrayList<>();
    private ArrayAdapter<String> habitSpinnerAdapter;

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

    private static final int MIN_EDITABLE_HABIT_ID = 4;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);


        toolbar = findViewById(R.id.toolbar_add_data);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Habit Score");
        }

        drawerLayout = findViewById(R.id.drawer_layout_add_data);
        navigationView = findViewById(R.id.nav_view_add_data);

        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        if (drawerToggle.getDrawerArrowDrawable() != null) {
            drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
        }
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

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
                // Already here
            } else if (itemId == R.id.nav_add_habit) {
                navIntent = new Intent(this, AddHabitActivity.class);
            } else if (itemId == R.id.nav_reminders_pi) {
                navIntent = new Intent(this, RemindandPIActivity.class);
            } else if (itemId == R.id.nav_edit_data) {
                navIntent = new Intent(this, EditDataActivity.class);
                if (currentlySelectedHabitInSpinner != null) {
                    navIntent.putExtra(EditDataActivity.EXTRA_PRESELECTED_HABIT_ID_FROM_ADD_DATA, currentlySelectedHabitInSpinner.getId());
                } else if (preselectedHabitId != -1L) {
                    navIntent.putExtra(EditDataActivity.EXTRA_PRESELECTED_HABIT_ID_FROM_ADD_DATA, preselectedHabitId);
                }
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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        bottomAppBar = findViewById(R.id.bottom_app_bar_add_data);
        bottomNavViewInBar = findViewById(R.id.bottom_navigation_view_in_bar_add_data);
        fabAddData = findViewById(R.id.fab_add_data_page);

        if (fabAddData != null) {
            fabAddData.setOnClickListener(v -> {
                try {
                    Intent homeIntent = new Intent(AddDataActivity.this, HomeActivity.class);
                    homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(homeIntent);
                    finish();
                } catch (Exception e) {
                    Toast.makeText(AddDataActivity.this, "Error opening Home.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (bottomNavViewInBar != null) {
            bottomNavViewInBar.setSelectedItemId(R.id.navigation_record_data);
            bottomNavViewInBar.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_record_data) {
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    try {
                        startActivity(new Intent(AddDataActivity.this, AddHabitActivity.class));
                    } catch (Exception e) {
                        Toast.makeText(AddDataActivity.this, "Error opening Add Habit.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            });
        }


        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getLongExtra(EXTRA_SELECTED_HABIT_ID, -1L);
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
        buttonEditHabit = findViewById(R.id.buttonEditHabit);
        aiAgentContainer = findViewById(R.id.aiAgentContainer);
        textViewAiResponse = findViewById(R.id.textViewAiResponse);
        textViewTapToAnalyze = findViewById(R.id.textViewTapToAnalyze);

        emojiButtons = Arrays.asList(emojiTear, emojiFrown, emojiNeutral, emojiSmile, emojiLaughing);

        habitSpinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<String>());
        habitSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(habitSpinnerAdapter);

        new LoadHabitsTask(this).execute();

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
                currentlySelectedHabitInSpinner = null;
                updateEditButtonVisibility();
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

        if (buttonEditHabit != null) {
            buttonEditHabit.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null && currentlySelectedHabitInSpinner.getId() >= MIN_EDITABLE_HABIT_ID) {
                    Intent editIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    editIntent.putExtra(AddHabitActivity.EXTRA_IS_EDIT_MODE, true);
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_ID, currentlySelectedHabitInSpinner.getId());
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_NAME, currentlySelectedHabitInSpinner.getName());
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_DESCRIPTION, currentlySelectedHabitInSpinner.getDescription());
                    editIntent.putExtra(AddHabitActivity.EXTRA_EDIT_HABIT_TYPE, currentlySelectedHabitInSpinner.getGoal());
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
            if (analysisResult != null && textViewAiResponse != null) {
                textViewAiResponse.setVisibility(View.VISIBLE);
                String responseText;
                if (analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                    responseText = analysisResult.getInsights();
                } else if (analysisResult.getError() != null) {
                    responseText = "Error: " + analysisResult.getError();
                } else {
                    responseText = "Analysis complete. No specific insights found or an unknown error occurred.";
                }
                textViewAiResponse.setCharacterDelay(10);
                textViewAiResponse.animateText(responseText);

                if(textViewTapToAnalyze != null && (analysisResult.getError() != null || (analysisResult.getInsights() == null && !analysisResult.getSuccess()))) {
                    textViewTapToAnalyze.setVisibility(View.VISIBLE);
                } else if (textViewTapToAnalyze != null && analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                    textViewTapToAnalyze.setVisibility(View.GONE);
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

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
                return new ArrayList<>();
            }
            try {
                return activity.dbHelper.getAllHabits();
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> loadedHabits) {
            AddDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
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
                Toast.makeText(activity, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
                activity.habitSpinnerAdapter.clear();
                activity.habitSpinnerAdapter.notifyDataSetChanged();
                activity.currentlySelectedHabitInSpinner = null;
            } else {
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
                            break;
                        }
                    }
                }

                if (selectionIndex < activity.habitSpinnerAdapter.getCount()) {
                    activity.spinnerSelectHabitForScore.setSelection(selectionIndex, true);
                } else if (!activity.habitList.isEmpty()){
                    activity.spinnerSelectHabitForScore.setSelection(0, true);
                } else {
                    activity.currentlySelectedHabitInSpinner = null;
                }
            }
            activity.updateEditButtonVisibility();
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
                    analysisResultLiveData.postValue(new AnalysisResult(false, null, "Error during analysis: " + e.getMessage()));
                }
            }).start();
        }
    }
}
