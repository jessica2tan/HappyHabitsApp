package com.example.happyhabits;

import android.content.Intent; // <<-- Add this import for Intent
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log; // For logging
import android.view.View;   // <<-- Add this import for View (used in OnClickListener)
import android.widget.Button; // <<-- Add this import for Button

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import java.lang.ref.WeakReference;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity"; // For Logcat filtering
    private HabitDbHelper dbHelper;
    private Button backendTestButton; // <<-- Declare the button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new HabitDbHelper(this);

        // --- Setup Button for Navigation ---
        backendTestButton = findViewById(R.id.bttn_backEndTest); // Make sure this ID exists in activity_home.xml
        if (backendTestButton != null) {
            backendTestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, BackendTestHabitTableActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "Button with ID 'bttn_backEndTest' not found. Navigation will not work.");
        }

        // --- Database Operations Examples ---
        // These will still run as before when MainActivity is created.
        // If you only want these to happen for testing elsewhere, you might comment them out here.

        // Example 1: Load all habits when the activity is created
        new LoadHabitsTask(this).execute();

        // Example 2: Insert a new habit (usually triggered by user input)
        // You would get these values from EditText fields or other UI elements
        // new InsertHabitTask(this, "Morning Jog", "bar", "Track daily morning jogs.", "Jog for 30 minutes daily.").execute();


        // Example 3: Insert a new score (usually triggered by user input)
        // For this example, let's assume we want to add a score for HabitID 1 ("Happy Life Tracker")
        // In a real app, you'd get the habitId and habitName dynamically.
        // new InsertScoreTask(this, 1, "Happy Life Tracker", 1, "Felt positive and productive!").execute();

        // To see the initial data, LoadHabitsTask is enough as it also triggers LoadScoresTask.
    }

    // --- AsyncTask for Loading Habits ---
    private static class LoadHabitsTask extends AsyncTask<Void, Void, List<Habit>> {
        private WeakReference<MainActivity> activityReference;

        LoadHabitsTask(MainActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            // This already logs if the database is created and initial data populated
            return activity.dbHelper.getAllHabits();
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }

            if (habits != null) {
                if (habits.isEmpty()) {
                    Log.i(TAG, "No habits found in the database.");
                } else {
                    Log.i(TAG, "--- Loaded Habits (" + habits.size() + ") ---");
                    for (Habit habit : habits) {
                        Log.d(TAG, "Habit: ID=" + habit.getId() + ", Name=" + habit.getName() + ", Viz=" + habit.getViz());
                        // For each habit, load its scores
                        new LoadScoresTask(activity, habit.getId()).execute();
                    }
                }
                // Here you would typically update your UI (e.g., populate a RecyclerView)
            } else {
                Log.e(TAG, "Failed to load habits or dbHelper was null.");
            }
        }
    }

    // --- AsyncTask for Loading Scores for a specific Habit ---
    private static class LoadScoresTask extends AsyncTask<Void, Void, List<HabitScore>> {
        private WeakReference<MainActivity> activityReference;
        private int habitId;

        LoadScoresTask(MainActivity context, int habitId) {
            activityReference = new WeakReference<>(context);
            this.habitId = habitId;
        }

        @Override
        protected List<HabitScore> doInBackground(Void... voids) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            return activity.dbHelper.getScoresForHabit(habitId);
        }

        @Override
        protected void onPostExecute(List<HabitScore> scores) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }

            if (scores != null) {
                Log.d(TAG, "--- Scores for Habit ID " + habitId + " (" + scores.size() + ") ---");
                if (scores.isEmpty()) {
                    Log.d(TAG, "No scores found for this habit.");
                } else {
                    for (HabitScore score : scores) {
                        Log.d(TAG, "  ScoreID: " + score.getScoreId() +
                                ", Value: " + score.getScore() +
                                ", Explanation: " + score.getExplanation() +
                                ", Timestamp: " + score.getTimestamp());
                    }
                }
                // Update UI related to scores for this specific habit
            } else {
                Log.e(TAG, "Failed to load scores for habit ID " + habitId);
            }
        }
    }

    // --- AsyncTask for Inserting a new Habit ---
    private static class InsertHabitTask extends AsyncTask<Void, Void, Long> {
        private WeakReference<MainActivity> activityReference;
        private String name, viz, description, goal;

        InsertHabitTask(MainActivity context, String name, String viz, String description, String goal) {
            activityReference = new WeakReference<>(context);
            this.name = name;
            this.viz = viz;
            this.description = description;
            this.goal = goal;
        }

        @Override
        protected Long doInBackground(Void... voids) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return -1L; // Indicate failure
            }
            return activity.dbHelper.insertHabit(name, viz, description, goal);
        }

        @Override
        protected void onPostExecute(Long newRowId) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }

            if (newRowId != -1) {
                Log.i(TAG, "New habit inserted successfully with ID: " + newRowId);
                // Optionally, refresh the habits list
                new LoadHabitsTask(activity).execute();
            } else {
                Log.e(TAG, "Failed to insert new habit.");
            }
        }
    }


    // --- AsyncTask for Inserting a new Score ---
    private static class InsertScoreTask extends AsyncTask<Void, Void, Long> {
        private WeakReference<MainActivity> activityReference;
        private int habitIdFk;
        private String habitName; // Denormalized, but good to have for direct display
        private int scoreValue;
        private String explanation;

        InsertScoreTask(MainActivity context, int habitIdFk, String habitName, int scoreValue, String explanation) {
            activityReference = new WeakReference<>(context);
            this.habitIdFk = habitIdFk;
            this.habitName = habitName;
            this.scoreValue = scoreValue;
            this.explanation = explanation;
        }

        @Override
        protected Long doInBackground(Void... voids) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return -1L; // Indicate failure
            }
            return activity.dbHelper.insertScore(habitIdFk, habitName, scoreValue, explanation);
        }

        @Override
        protected void onPostExecute(Long newRowId) {
            MainActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }

            if (newRowId != -1) {
                Log.i(TAG, "New score inserted successfully for Habit ID " + habitIdFk + " with Score ID: " + newRowId);
                // Optionally, refresh the scores list for this specific habit
                new LoadScoresTask(activity, habitIdFk).execute();
            } else {
                Log.e(TAG, "Failed to insert new score for Habit ID " + habitIdFk);
            }
        }
    }


    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close(); // Close the database helper when the activity is destroyed
            Log.d(TAG, "Database helper closed.");
        }
        super.onDestroy();
    }
}