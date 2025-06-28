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
import android.widget.ImageView; // <<<< IMPORT ImageView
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

import java.lang.ref.WeakReference;
import java.util.List;

public class BackendTestHabitTableActivity extends AppCompatActivity {

    private static final String TAG = "NAV_DEBUG";
    private TableLayout tableLayoutHabits;
    private HabitDbHelper dbHelper;
    private Button buttonNavigateToAddHabit;
    private Button buttonNavigateToAddDataScore;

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

        buttonNavigateToAddHabit = findViewById(R.id.buttonNavigateToAddHabit);
        if (buttonNavigateToAddHabit != null) {
            buttonNavigateToAddHabit.setOnClickListener(v -> {
                Intent intent = new Intent(BackendTestHabitTableActivity.this, AddHabitActivity.class);
                startActivity(intent);
            });
        } else {
            Log.e(TAG, "BackendTest: buttonNavigateToAddHabit IS NULL.");
        }

        buttonNavigateToAddDataScore = findViewById(R.id.buttonNavigateToAddDataScore);
        if (buttonNavigateToAddDataScore != null) {
            buttonNavigateToAddDataScore.setOnClickListener(v -> {
                Intent intent = new Intent(BackendTestHabitTableActivity.this, AddDataActivity.class);
                startActivity(intent);
            });
        } else {
            Log.e(TAG, "BackendTest: buttonNavigateToAddDataScore IS NULL.");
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
        // Added "Icon" header
        String[] headers = {"Icon", "ID", "Name", "Viz", "Description", "Goal"}; // <<<< ADDED "Icon"
        for (String header : headers) {
            TextView textView = new TextView(this);
            textView.setText(header);
            textView.setTypeface(null, Typeface.BOLD);
            textView.setPadding(16, 8, 16, 8);
            textView.setGravity(Gravity.START); // Use START for LTR/RTL consistency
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
            params.span = 6; // <<<< UPDATE SPAN TO MATCH NUMBER OF HEADERS
            tv.setLayoutParams(params);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            dataRow.addView(tv);
            tableLayoutHabits.addView(dataRow);
            return;
        }

        for (Habit habit : habits) {
            TableRow dataRow = new TableRow(this);
            dataRow.setPadding(0, 4, 0, 4);
            dataRow.setGravity(Gravity.CENTER_VERTICAL); // Align items vertically in the row

            // --- Add ImageView for the Icon ---
            ImageView ivIcon = new ImageView(this);
            String iconName = habit.getImageResourceName();
            if (iconName != null && !iconName.isEmpty()) {
                int imageResId = getResources().getIdentifier(iconName, "drawable", getPackageName());
                if (imageResId != 0) {
                    ivIcon.setImageResource(imageResId);
                } else {
                    // Set a placeholder if icon not found or leave blank
                    ivIcon.setImageResource(R.drawable.ic_launcher_foreground); // Example placeholder
                    Log.w(TAG, "Drawable resource not found for table display: " + iconName);
                }
            } else {
                // Set a placeholder if iconName is null or empty
                ivIcon.setImageResource(R.drawable.ic_launcher_foreground); // Example placeholder
            }
            TableRow.LayoutParams imageParams = new TableRow.LayoutParams(
                    100, // Fixed width for icon (e.g., 100 pixels)
                    100  // Fixed height for icon
            );
            imageParams.setMargins(16, 8, 16, 8);
            ivIcon.setLayoutParams(imageParams);
            ivIcon.setScaleType(ImageView.ScaleType.FIT_CENTER); // Adjust scaling as needed
            dataRow.addView(ivIcon);

            // --- Add other TextViews ---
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

            // --- Optional: Add a divider ---
            View divider = new View(this);
            TableRow.LayoutParams dividerParams = new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 2); // height 2px
            dividerParams.span = 6; // <<<< UPDATE SPAN
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(Color.parseColor("#D3D3D3")); // Light gray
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
            activity.tableLayoutHabits.removeAllViews(); // Clear previous data
            activity.addHeadersToTable(); // Add headers first

            if (habits != null) {
                Log.d(ASYNC_TAG, "LoadHabits: Habits loaded for TableLayout: " + habits.size());
                activity.addDataToTable(habits);
            } else {
                Log.e(ASYNC_TAG, "LoadHabits: Failed to load habits for TableLayout.");
                Toast.makeText(activity, "Failed to load habits.", Toast.LENGTH_SHORT).show();
                activity.addDataToTable(null); // Display "No habits found"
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