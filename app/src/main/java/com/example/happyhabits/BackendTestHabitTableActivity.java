package com.example.happyhabits;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;

// If AddHabitActivity and AddDataActivity are in the same package 'com.example.happyhabits',
// explicit imports might not be strictly needed, but it's good practice.
import com.example.happyhabits.AddHabitActivity;
import com.example.happyhabits.AddDataActivity; // <<<< IMPORT FOR NEW ACTIVITY

import java.lang.ref.WeakReference;
import java.util.List;

public class BackendTestHabitTableActivity extends AppCompatActivity {

    private static final String TAG = "NAV_DEBUG";
    private TableLayout tableLayoutHabits;
    private HabitDbHelper dbHelper;
    private Button buttonNavigateToAddHabit;
    private Button buttonNavigateToAddDataScore; // <<<< VARIABLE FOR THE NEW BUTTON

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_z_backendtest_habittable);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_content_backendtest), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tableLayoutHabits = findViewById(R.id.tableLayoutHabits);
        dbHelper = new HabitDbHelper(this);

        // --- Initialize "Add New Habit" Button ---
        buttonNavigateToAddHabit = findViewById(R.id.buttonNavigateToAddHabit);
        Log.d(TAG, "BackendTest: Attempting to find buttonNavigateToAddHabit.");

        if (buttonNavigateToAddHabit != null) {
            Log.d(TAG, "BackendTest: buttonNavigateToAddHabit FOUND! Setting OnClickListener.");
            buttonNavigateToAddHabit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "BackendTest: Add Habit button CLICKED!");
                    Intent intent = new Intent(BackendTestHabitTableActivity.this, AddHabitActivity.class);
                    try {
                        startActivity(intent);
                        Log.d(TAG, "BackendTest: startActivity(AddHabitActivity) CALLED successfully.");
                    } catch (Exception e) {
                        Log.e(TAG, "BackendTest: ERROR starting AddHabitActivity", e);
                    }
                }
            });
        } else {
            Log.e(TAG, "BackendTest: buttonNavigateToAddHabit IS NULL. Check XML ID 'buttonNavigateToAddHabit' in activity_z_backendtest_habittable.xml.");
        }

        // --- Initialize "Add Data/Score" Button ---
        buttonNavigateToAddDataScore = findViewById(R.id.buttonNavigateToAddDataScore); // <<<< FIND NEW BUTTON
        Log.d(TAG, "BackendTest: Attempting to find buttonNavigateToAddDataScore.");

        if (buttonNavigateToAddDataScore != null) {
            Log.d(TAG, "BackendTest: buttonNavigateToAddDataScore FOUND! Setting OnClickListener.");
            buttonNavigateToAddDataScore.setOnClickListener(new View.OnClickListener() { // <<<< SET ONCLICK LISTENER
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "BackendTest: Add Data/Score button CLICKED!");
                    Intent intent = new Intent(BackendTestHabitTableActivity.this, AddDataActivity.class);
                    try {
                        startActivity(intent);
                        Log.d(TAG, "BackendTest: startActivity(AddDataActivity) CALLED successfully.");
                    } catch (Exception e) {
                        Log.e(TAG, "BackendTest: ERROR starting AddDataActivity", e);
                    }
                }
            });
        } else {
            Log.e(TAG, "BackendTest: buttonNavigateToAddDataScore IS NULL. Check XML ID 'buttonNavigateToAddDataScore' in activity_z_backendtest_habittable.xml.");
        }

        new LoadAndDisplayHabitsTask(this).execute();
    }

    private void refreshHabitTable() {
        new LoadAndDisplayHabitsTask(this).execute();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "BackendTest: onResume called, refreshing table.");
        refreshHabitTable();
    }

    private void addHeadersToTable() {
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.LTGRAY);
        headerRow.setPadding(0, 8, 0, 8);
        String[] headers = {"ID", "Name", "Viz", "Description", "Goal"};
        for (String header : headers) {
            TextView textView = new TextView(this);
            textView.setText(header);
            textView.setTypeface(null, Typeface.BOLD);
            textView.setPadding(16, 8, 16, 8);
            textView.setGravity(Gravity.START);
            headerRow.addView(textView);
        }
        tableLayoutHabits.addView(headerRow);
    }

    private void addDataToTable(List<Habit> habits) {
        if (habits == null || habits.isEmpty()) {
            TableRow dataRow = new TableRow(this);
            TextView tv = new TextView(this);
            tv.setText("No habits found.");
            tv.setPadding(16, 16, 16, 16);
            TableRow.LayoutParams params = new TableRow.LayoutParams();
            params.span = 5; // Ensure this matches the number of columns
            tv.setLayoutParams(params);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            dataRow.addView(tv);
            tableLayoutHabits.addView(dataRow);
            return;
        }
        for (Habit habit : habits) {
            TableRow dataRow = new TableRow(this);
            dataRow.setPadding(0, 4, 0, 4);

            TextView tvId = new TextView(this);
            tvId.setText(String.valueOf(habit.getId()));
            tvId.setPadding(16, 8, 16, 8);
            tvId.setGravity(Gravity.START);
            dataRow.addView(tvId);

            TextView tvName = new TextView(this);
            tvName.setText(habit.getName());
            tvName.setPadding(16, 8, 16, 8);
            tvName.setGravity(Gravity.START);
            dataRow.addView(tvName);

            TextView tvViz = new TextView(this);
            tvViz.setText(habit.getViz());
            tvViz.setPadding(16, 8, 16, 8);
            tvViz.setGravity(Gravity.START);
            dataRow.addView(tvViz);

            TextView tvDescription = new TextView(this);
            tvDescription.setText(habit.getDescription());
            tvDescription.setPadding(16, 8, 16, 8);
            tvDescription.setGravity(Gravity.START);
            dataRow.addView(tvDescription);

            TextView tvGoal = new TextView(this);
            tvGoal.setText(habit.getGoal() != null ? habit.getGoal() : "");
            tvGoal.setPadding(16, 8, 16, 8);
            tvGoal.setGravity(Gravity.START);
            dataRow.addView(tvGoal);

            tableLayoutHabits.addView(dataRow);

            View divider = new View(this);
            divider.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.DKGRAY);
            tableLayoutHabits.addView(divider);
        }
    }

    private static class LoadAndDisplayHabitsTask extends AsyncTask<Void, Void, List<Habit>> {
        private WeakReference<BackendTestHabitTableActivity> activityReference;
        private static final String ASYNC_TAG = "NAV_DEBUG_AsyncTask";

        LoadAndDisplayHabitsTask(BackendTestHabitTableActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.w(ASYNC_TAG, "LoadHabits: Activity or dbHelper null or finishing in doInBackground.");
                return null;
            }
            Log.d(ASYNC_TAG, "LoadHabits: doInBackground - Loading all habits.");
            return activity.dbHelper.getAllHabits();
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.tableLayoutHabits == null) {
                Log.w(ASYNC_TAG, "LoadHabits: Activity or tableLayout null or finishing in onPostExecute.");
                return;
            }

            Log.d(ASYNC_TAG, "LoadHabits: onPostExecute - Clearing and adding headers.");
            activity.tableLayoutHabits.removeAllViews();
            activity.addHeadersToTable();

            if (habits != null) {
                Log.d(ASYNC_TAG, "LoadHabits: Habits loaded for TableLayout: " + habits.size());
                activity.addDataToTable(habits);
            } else {
                Log.e(ASYNC_TAG, "LoadHabits: Failed to load habits for TableLayout.");
                Toast.makeText(activity, "Failed to load habits.", Toast.LENGTH_SHORT).show();
                // Call addDataToTable with null to display "No habits found" if needed.
                activity.addDataToTable(null);
            }
        }
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "BackendTest: onDestroy called.");
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}