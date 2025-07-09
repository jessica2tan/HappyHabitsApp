package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout; // Import FrameLayout
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider; // Import ViewModelProvider
import androidx.lifecycle.ViewModel;          // Import ViewModel
import androidx.lifecycle.MutableLiveData;  // Import MutableLiveData
import androidx.lifecycle.Observer;        // Import Observer

// Import your AI classes
import com.example.happyhabits.ai.HabitAnalyzerAgent;
import com.example.happyhabits.ai.AnalysisResult;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Import kotlinx.coroutines if your AI agent uses them (it does)
// For Java, you'd typically handle this within the ViewModel with LiveData or callbacks.
// The HabitAnalyzerAgent is in Kotlin, so its suspend functions are handled by Kotlin coroutines.
// The ViewModel will bridge this.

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
    private FrameLayout aiAgentContainer; // Changed from ImageView to FrameLayout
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

        // Initialize AI Agent
        habitAnalyzerAgent = new HabitAnalyzerAgent(this);

        // Initialize ViewModel
        addDataViewModel = new ViewModelProvider(this).get(AddDataViewModel.class);
        addDataViewModel.setHabitAnalyzerAgent(habitAnalyzerAgent);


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
        aiAgentContainer = findViewById(R.id.aiAgentContainer); // Use the FrameLayout ID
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
                // Clear AI response when habit changes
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

        // Set OnClickListener for AI Agent
        if (aiAgentContainer != null) {
            aiAgentContainer.setOnClickListener(v -> {
                if (currentlySelectedHabitInSpinner != null) {
                    textViewAiResponse.setVisibility(View.VISIBLE);
                    textViewAiResponse.setText("Analyzing... please wait.");
                    // Hide "tap to analyze" text
                    if(textViewTapToAnalyze != null) textViewTapToAnalyze.setVisibility(View.GONE);

                    // Call ViewModel to analyze
                    addDataViewModel.analyzeHabit(currentlySelectedHabitInSpinner.getId(), currentlySelectedHabitInSpinner.getName());
                } else {
                    Toast.makeText(this, "Please select a habit to analyze.", Toast.LENGTH_SHORT).show();
                }
            });
        }


        // Observe LiveData for AI response
        addDataViewModel.getAnalysisResultLiveData().observe(this, new Observer<AnalysisResult>() {
            @Override
            public void onChanged(AnalysisResult analysisResult) {
                if (analysisResult != null) {
                    textViewAiResponse.setVisibility(View.VISIBLE);
                    if (analysisResult.getSuccess() && analysisResult.getInsights() != null) {
                        textViewAiResponse.setText(analysisResult.getInsights());
                    } else if (analysisResult.getError() != null) {
                        textViewAiResponse.setText("Error: " + analysisResult.getError());
                    } else {
                        textViewAiResponse.setText("Analysis complete. No specific insights found or an unknown error occurred.");
                    }
                    // Show "tap to analyze" text again if needed, or keep it hidden until next habit selection
                    if(textViewTapToAnalyze != null && (analysisResult.getError() != null || analysisResult.getInsights() == null)) {
                        textViewTapToAnalyze.setVisibility(View.VISIBLE);
                    }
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
                    finish(); // Finish AddDataActivity to prevent it from stacking
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    // Already here
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Intent addHabitIntent = new Intent(AddDataActivity.this, AddHabitActivity.class);
                    // Consider if you want to finish this activity or not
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
            if(selectedEmojiScore == null) { // Only reset if no emoji was actively selected
                resetEmojiScales();
            }
        } else {
            editTextScoreValue.setVisibility(View.VISIBLE);
            emojiScoreLayout.setVisibility(View.GONE);
            selectedEmojiScore = null; // Reset emoji score when switching away from emoji UI
            resetEmojiScales(); // Ensure all emojis are reset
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
            // Toast.makeText(this, "Selected: " + scoreValue, Toast.LENGTH_SHORT).show(); // Optional: less intrusive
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
                animateScale(eb, NORMAL_SCALE, 0); // Use 0 duration for immediate reset
            }
        }
    }


    private void loadHabitsIntoSpinner() {
        // This is a DB operation, consider moving to ViewModel or AsyncTask if it becomes slow
        habitList = dbHelper.getAllHabits();
        habitNamesForSpinner.clear();

        if (habitList.isEmpty()) {
            Toast.makeText(this, "No habits found. Please add habits first.", Toast.LENGTH_LONG).show();
            buttonSubmitScore.setEnabled(false);
            if (buttonViewData != null) buttonViewData.setEnabled(false);
            if (buttonEditHabit != null) buttonEditHabit.setVisibility(View.GONE);
            spinnerSelectHabitForScore.setEnabled(false);
            aiAgentContainer.setEnabled(false); // Disable AI agent if no habits
        } else {
            buttonSubmitScore.setEnabled(true);
            if (buttonViewData != null) buttonViewData.setEnabled(true);
            spinnerSelectHabitForScore.setEnabled(true);
            aiAgentContainer.setEnabled(true); // Enable AI agent
        }

        int selectionIndex = 0; // Default to the first item
        Habit tempPreselectedHabit = null;

        for (int i = 0; i < habitList.size(); i++) {
            Habit habit = habitList.get(i);
            habitNamesForSpinner.add(habit.getName());
            if (preselectedHabitId != -1 && habit.getId() == preselectedHabitId) {
                selectionIndex = i;
                tempPreselectedHabit = habit;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, habitNamesForSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSelectHabitForScore.setAdapter(adapter);

        if (!habitList.isEmpty()) {
            if (tempPreselectedHabit != null) {
                currentlySelectedHabitInSpinner = tempPreselectedHabit;
                spinnerSelectHabitForScore.setSelection(selectionIndex);
            } else { // Default to first item if no preselection or preselection not found
                spinnerSelectHabitForScore.setSelection(0); // Set to first item
                currentlySelectedHabitInSpinner = habitList.get(0);
            }
        } else {
            currentlySelectedHabitInSpinner = null;
        }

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
        // DB operation, can be moved to ViewModel if it causes UI lag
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
            // Potentially refresh AI analysis if it was visible and successful
            // For now, let user tap again to re-analyze with new data
            if (textViewAiResponse.getVisibility() == View.VISIBLE) {
                textViewAiResponse.setText("Score submitted. Tap AI agent to re-analyze with new data.");
                if(textViewTapToAnalyze != null) textViewTapToAnalyze.setVisibility(View.VISIBLE);
            }

        } else {
            Toast.makeText(this, "Error submitting score.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- AddDataViewModel ---
    // You can also put this in its own AddDataViewModel.java file for better organization
    public static class AddDataViewModel extends ViewModel {
        private HabitAnalyzerAgent habitAnalyzerAgent;
        private final MutableLiveData<AnalysisResult> analysisResultLiveData = new MutableLiveData<>();

        // Setter for dependency injection (or pass via constructor)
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

            // Launch a coroutine using viewModelScope (Kotlin extension, requires androidx.lifecycle:lifecycle-viewmodel-ktx:2.x.x)
            // Since HabitAnalyzerAgent.analyzeHabitScores is a suspend function,
            // we need to call it from a coroutine.
            // For Java ViewModels, you might use a Handler or Executor to run it on a background thread
            // and then postValue to LiveData.
            // However, since the agent is in Kotlin and uses suspend, the best way from a Java
            // ViewModel is more complex or involves making the Kotlin agent return a ListenableFuture
            // or use callbacks.

            // Simplest approach if you're keeping the agent as is (Kotlin suspend):
            // This will block the thread it's called on if not handled carefully.
            // A proper solution involves Kotlin coroutines or making the agent more Java-friendly.

            // Let's assume for now we'll launch a simple thread here for the demo.
            // In a real app, use viewModelScope from Kotlin or a proper Executor.
            new Thread(() -> {
                try {
                    // This is a direct call to a suspend function from Java. This won't directly work
                    // as suspend functions need a coroutine context.
                    // AnalysisResult result = habitAnalyzerAgent.analyzeHabitScores(habitId, habitName); // THIS WON'T COMPILE
                    // analysisResultLiveData.postValue(result);

                    // --- TEMPORARY WORKAROUND FOR JAVA CALLING SUSPEND ---
                    // This is a placeholder. You'll need to correctly launch a coroutine.
                    // The HabitAnalyzerAgent should ideally be called from a Kotlin coroutine scope.
                    // If your ViewModel is Java, you'd usually have the agent use callbacks or return ListenableFuture.

                    // For now, to make it somewhat work without adding Kotlin coroutine dependencies to Java directly:
                    // We will *simulate* the call. You NEED to fix this part for real execution.
                    // One way is to add a wrapper in your Kotlin agent that returns a Future or uses a callback.

                    // Let's pretend we have a blocking version for now (NOT RECOMMENDED for suspend functions)
                    // Or, if your HabitAnalyzerAgent.analyzeHabitScores can be called from a plain thread
                    // and handles its own coroutine launching internally (which it does with withContext(Dispatchers.IO)),
                    // then this *might* work, but it's not the cleanest way to bridge Kotlin suspend to Java.

                    // If your analyzeHabitScores is well-behaved and doesn't crash when called
                    // from a non-coroutine context (because it creates its own withContext),
                    // this might proceed.
                    // However, the standard practice is to call suspend functions from a coroutine.

                    // Since your HabitAnalyzerAgent has its own `withContext(Dispatchers.IO)`
                    // let's try calling it. This is not best practice for Java interop with suspend funcs.
                    // The correct way is to use `kotlinx.coroutines.runBlocking` (if you must block)
                    // or launch a coroutine properly.

                    // For simplicity in this example, let's assume you've made a version of
                    // analyzeHabitScores in your Kotlin agent that is callable from Java
                    // without needing a coroutine scope directly from the Java side,
                    // or you handle the coroutine launch within the agent itself when called from Java.

                    // **Given your current HabitAnalyzerAgent, it uses `withContext(Dispatchers.IO)` internally,
                    // which is good. The direct call *might* work if you're not on the main thread,
                    // but it's cleaner to handle the suspend nature properly.**

                    // The following is a conceptual placeholder.
                    // You would typically launch a coroutine in your ViewModel if it were Kotlin.
                    // Since it's Java, you need a bridge.

                    // Let's assume you have a way to call it.
                    // A proper way is to use `GlobalScope.launch` in Kotlin or similar,
                    // or make your analyzeHabitScores return ListenableFuture or use callbacks.

                    // For the sake AI Studio, let's simplify and assume the call can be made.
                    // You'll need to adjust how `analyzeHabitScores` (a suspend function) is called from Java.
                    // This is the trickiest part of Java-Kotlin interop with coroutines.

                    // For now, I will write it as if the suspend function can be called and will block.
                    // THIS IS NOT THE IDEAL WAY FOR PRODUCTION.
                    try {
                        // This direct call to a suspend function is problematic from Java.
                        // You should use a coroutine builder if calling from Kotlin, or a bridge.
                        // For this example, let's assume your HabitAnalyzerAgent has a non-suspend wrapper
                        // or you are handling the threading appropriately.
                        // I will proceed as if this call can be made for demonstration.

                        // Create a dummy result for now because calling suspend from Java directly is complex.
                        // AnalysisResult result = new AnalysisResult(false, null, "AI analysis not fully implemented in Java ViewModel yet.");

                        // To properly call the suspend function, you'd need to use something like:
                        // kotlinx.coroutines.BuildersKt.runBlocking(kotlinx.coroutines.Dispatchers.getIO(), (continuation) ->
                        //    habitAnalyzerAgent.analyzeHabitScores(habitId, habitName, continuation)
                        // );
                        // This requires adding kotlinx-coroutines-core as a dependency.

                        // For now, let's assume you'll replace this with the correct coroutine call
                        // or a Java-friendly wrapper in your Kotlin agent.
                        // Let's create a placeholder for the result.
                        AnalysisResult result = habitAnalyzerAgent.analyzeHabitScoresBlocking(habitId, habitName); // Assume you create this blocking wrapper
                        analysisResultLiveData.postValue(result);

                    } catch (Exception e) {
                        Log.e(TAG, "Error in ViewModel during analysis: ", e);
                        analysisResultLiveData.postValue(new AnalysisResult(false, null, "Internal error during analysis. Check logs."));
                    }


                } catch (Exception e) {
                    Log.e(TAG, "Error analyzing habit in ViewModel: " + e.getMessage(), e);
                    analysisResultLiveData.postValue(new AnalysisResult(false, null, "Error: " + e.getMessage()));
                }
            }).start();
        }
    }
}
