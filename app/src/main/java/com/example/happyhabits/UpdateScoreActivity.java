package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;

public class UpdateScoreActivity extends AppCompatActivity {

    private static final String TAG = "UpdateScoreActivity";

    public static final String EXTRA_SCORE_ID = "com.example.happyhabits.EXTRA_SCORE_ID";
    public static final String EXTRA_HABIT_ID_FK = "com.example.happyhabits.EXTRA_HABIT_ID_FK";

    private TextView textViewHabitNameDisplay_Update;
    private TextView textViewScoreInputLabel_Update;
    private LinearLayout emojiScoreLayoutUpdate;
    private EditText editTextUpdateScoreValue;
    private EditText editTextUpdateScoreExplanation;
    private Button buttonSaveUpdatedScore;
    private Button buttonCancelScoreUpdate;

    private ImageButton emojiTearUpdate, emojiFrownUpdate, emojiNeutralUpdate, emojiSmileUpdate, emojiLaughingUpdate;
    private List<ImageButton> emojiButtonsUpdate;

    private HabitDbHelper dbHelper;
    private HabitScore currentHabitScore; // Holds the original score entry being edited
    private Habit currentHabit;

    private Integer selectedEmojiScore = null;
    private static final String HAPPY_LIFE_TRACKER_NAME = "Happy Life Tracker";

    private static final float SELECTED_SCALE = 1.2f;
    private static final float NORMAL_SCALE = 1.0f;
    private static final long SCALE_DURATION = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_score);

        Toolbar toolbar = findViewById(R.id.toolbar_update_score);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Update Score");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new HabitDbHelper(this);

        textViewHabitNameDisplay_Update = findViewById(R.id.textViewHabitNameDisplay_Update);
        textViewScoreInputLabel_Update = findViewById(R.id.textViewScoreInputLabel_Update);
        emojiScoreLayoutUpdate = findViewById(R.id.emoji_score_layout_update);
        editTextUpdateScoreValue = findViewById(R.id.editTextUpdateScoreValue);
        editTextUpdateScoreExplanation = findViewById(R.id.editTextUpdateScoreExplanation);
        buttonSaveUpdatedScore = findViewById(R.id.buttonSaveUpdatedScore);
        buttonCancelScoreUpdate = findViewById(R.id.buttonCancelScoreUpdate);

        emojiTearUpdate = findViewById(R.id.emojiTearUpdate);
        emojiFrownUpdate = findViewById(R.id.emojiFrownUpdate);
        emojiNeutralUpdate = findViewById(R.id.emojiNeutralUpdate);
        emojiSmileUpdate = findViewById(R.id.emojiSmileUpdate);
        emojiLaughingUpdate = findViewById(R.id.emojiLaughingUpdate);

        emojiButtonsUpdate = Arrays.asList(emojiTearUpdate, emojiFrownUpdate, emojiNeutralUpdate, emojiSmileUpdate, emojiLaughingUpdate);

        Intent intent = getIntent();
        int scoreId = -1;

        if (intent != null && intent.hasExtra(EXTRA_SCORE_ID)) {
            scoreId = intent.getIntExtra(EXTRA_SCORE_ID, -1);
        }

        if (scoreId == -1) {
            Log.e(TAG, "Score ID not passed or invalid in UpdateScoreActivity.");
            Toast.makeText(this, "Error: Score details not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        new LoadScoreAndHabitTask(this).execute(scoreId);

        setupAllEmojiClickListenersUpdate();

        buttonSaveUpdatedScore.setOnClickListener(v -> saveUpdatedScore());
        buttonCancelScoreUpdate.setOnClickListener(v -> finish());
    }

    private void populateAndSetupUI() {
        if (currentHabitScore == null || currentHabit == null) {
            Toast.makeText(this, "Could not load score or habit details.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "currentHabitScore or currentHabit is null after loading.");
            finish();
            return;
        }

        textViewHabitNameDisplay_Update.setText("Habit: " + currentHabit.getName());
        // Populate the explanation from the loaded score
        editTextUpdateScoreExplanation.setText(currentHabitScore.getExplanation());

        updateScoreInputUI();
    }

    private void updateScoreInputUI() {
        if (currentHabit == null) {
            Log.e(TAG, "updateScoreInputUI: currentHabit is null. Cannot determine UI type.");
            Toast.makeText(this, "Error displaying score input fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (HAPPY_LIFE_TRACKER_NAME.equalsIgnoreCase(currentHabit.getName())) {
            textViewScoreInputLabel_Update.setText("Select Score:");
            editTextUpdateScoreValue.setVisibility(View.GONE);
            emojiScoreLayoutUpdate.setVisibility(View.VISIBLE);
            editTextUpdateScoreValue.setText(""); // Clear numerical input
            selectedEmojiScore = currentHabitScore.getScore(); // Pre-select based on loaded score
            resetEmojiScalesUpdate(true);
        } else {
            textViewScoreInputLabel_Update.setText("Score Value:");
            editTextUpdateScoreValue.setVisibility(View.VISIBLE);
            emojiScoreLayoutUpdate.setVisibility(View.GONE);
            editTextUpdateScoreValue.setText(String.valueOf(currentHabitScore.getScore()));
            selectedEmojiScore = null;
            resetEmojiScalesUpdate(false);
        }
    }

    private void setupAllEmojiClickListenersUpdate() {
        setupIndividualEmojiClickListenerUpdate(emojiTearUpdate, -2);
        setupIndividualEmojiClickListenerUpdate(emojiFrownUpdate, -1);
        setupIndividualEmojiClickListenerUpdate(emojiNeutralUpdate, 0);
        setupIndividualEmojiClickListenerUpdate(emojiSmileUpdate, 1);
        setupIndividualEmojiClickListenerUpdate(emojiLaughingUpdate, 2);
    }

    private void setupIndividualEmojiClickListenerUpdate(ImageButton button, final int scoreValue) {
        if (button == null) return;
        button.setOnClickListener(v -> {
            selectedEmojiScore = scoreValue;
            for (ImageButton eb : emojiButtonsUpdate) {
                if (eb != null) animateScaleUpdate(eb, NORMAL_SCALE, SCALE_DURATION);
            }
            animateScaleUpdate(button, SELECTED_SCALE, SCALE_DURATION);
        });
    }

    private void animateScaleUpdate(View view, float scale, long duration) {
        if (view == null) return;
        view.animate()
                .scaleX(scale)
                .scaleY(scale)
                .setDuration(duration)
                .start();
    }

    private void resetEmojiScalesUpdate(boolean highlightSelected) {
        for (ImageButton eb : emojiButtonsUpdate) {
            if (eb != null) {
                int buttonScoreValue;
                try {
                    // IMPORTANT: Ensure your ImageButtons in XML have android:contentDescription
                    // set to their respective integer score values (e.g., "-2", "0", "1").
                    buttonScoreValue = Integer.parseInt(eb.getContentDescription().toString());
                } catch (NumberFormatException | NullPointerException e) {
                    Log.w(TAG, "resetEmojiScalesUpdate: Could not parse score from content description for an emoji button or contentDescription is null. ID: " + eb.getId());
                    // Default to not selected if contentDescription is missing or invalid
                    animateScaleUpdate(eb, NORMAL_SCALE, 0);
                    continue;
                }

                boolean isSelected = highlightSelected && selectedEmojiScore != null &&
                        buttonScoreValue == selectedEmojiScore;
                animateScaleUpdate(eb, isSelected ? SELECTED_SCALE : NORMAL_SCALE, 0);
            }
        }
    }

    private void saveUpdatedScore() {
        if (currentHabitScore == null || currentHabit == null) {
            Toast.makeText(this, "Error: Cannot save, original score details missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        int newScoreValue;

        if (HAPPY_LIFE_TRACKER_NAME.equalsIgnoreCase(currentHabit.getName())) {
            if (selectedEmojiScore == null) {
                Toast.makeText(this, "Please select an emoji score.", Toast.LENGTH_SHORT).show();
                return;
            }
            newScoreValue = selectedEmojiScore;
        } else {
            String scoreStr = editTextUpdateScoreValue.getText().toString().trim();
            if (scoreStr.isEmpty()) {
                editTextUpdateScoreValue.setError("Score cannot be empty.");
                editTextUpdateScoreValue.requestFocus();
                return;
            }
            try {
                newScoreValue = Integer.parseInt(scoreStr);
            } catch (NumberFormatException e) {
                editTextUpdateScoreValue.setError("Invalid score format.");
                editTextUpdateScoreValue.requestFocus();
                return;
            }
        }

        String newExplanation = editTextUpdateScoreExplanation.getText().toString().trim();

        // Since HabitScore is immutable (no setters), create a new HabitScore object
        // with the updated values, reusing the original IDs and timestamp.
        HabitScore updatedScoreDetails = new HabitScore(
                currentHabitScore.getScoreId(),       // Original score ID
                currentHabitScore.getHabitIdFk(),     // Original habit foreign key
                currentHabitScore.getHabitName(),     // Original habit name (if needed by DB update, or just for completeness)
                newScoreValue,                        // New score value from UI
                newExplanation,                       // New explanation from UI
                currentHabitScore.getTimestamp()      // Original timestamp
        );

        // Pass this new object (which contains all necessary info) to the AsyncTask
        new UpdateScoreDbTask(this).execute(updatedScoreDetails);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Using a simple Pair class. Consider androidx.core.util.Pair or a dedicated data class.
    private static class Pair<F, S> {
        public final F first;
        public final S second;

        public Pair(F first, S second) {
            this.first = first;
            this.second = second;
        }
    }

    private static class LoadScoreAndHabitTask extends AsyncTask<Integer, Void, Pair<HabitScore, Habit>> {
        private final WeakReference<UpdateScoreActivity> activityReference;

        LoadScoreAndHabitTask(UpdateScoreActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected Pair<HabitScore, Habit> doInBackground(Integer... params) {
            UpdateScoreActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            int scoreId = params[0];
            HabitScore habitScore = activity.dbHelper.getScoreById(scoreId);
            if (habitScore != null) {
                Habit habit = activity.dbHelper.getHabitById(habitScore.getHabitIdFk());
                if (habit != null) {
                    return new Pair<>(habitScore, habit);
                } else {
                    Log.e(TAG, "LoadScoreAndHabitTask: Habit not found for ID: " + habitScore.getHabitIdFk());
                }
            } else {
                Log.e(TAG, "LoadScoreAndHabitTask: Score not found for ID: " + scoreId);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Pair<HabitScore, Habit> result) {
            UpdateScoreActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }
            if (result != null && result.first != null && result.second != null) {
                activity.currentHabitScore = result.first; // This is the original HabitScore
                activity.currentHabit = result.second;
                activity.populateAndSetupUI();
            } else {
                Toast.makeText(activity, "Failed to load score or habit details.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "No score/habit found or error during loading in LoadScoreAndHabitTask. Finishing activity.");
                activity.finish();
            }
        }
    }

    private static class UpdateScoreDbTask extends AsyncTask<HabitScore, Void, Boolean> {
        private final WeakReference<UpdateScoreActivity> activityReference;

        UpdateScoreDbTask(UpdateScoreActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected Boolean doInBackground(HabitScore... params) {
            UpdateScoreActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return false;
            }
            // scoreWithUpdates is the new HabitScore object created in saveUpdatedScore()
            HabitScore scoreWithUpdates = params[0];

            int rowsAffected = activity.dbHelper.updateScore(
                    scoreWithUpdates.getScoreId(),      // ID of the score to update
                    scoreWithUpdates.getScore(),        // The new score value
                    scoreWithUpdates.getExplanation()   // The new explanation
            );
            return rowsAffected > 0;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            UpdateScoreActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }
            if (success) {
                Toast.makeText(activity, "Score updated successfully!", Toast.LENGTH_SHORT).show();
                activity.setResult(RESULT_OK);
                activity.finish();
            } else {
                Toast.makeText(activity, "Failed to update score.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // dbHelper will be closed automatically when the Activity is destroyed
        // if it was opened with the Activity context.
        // No explicit call to dbHelper.close() is strictly necessary here for simple cases.
    }
}
