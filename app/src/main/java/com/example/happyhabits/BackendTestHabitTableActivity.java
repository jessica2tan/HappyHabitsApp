package com.example.happyhabits;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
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

    private static final String TAG = "BackendTestActivity";
    private TableLayout tableLayoutHabits;
    private HabitDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_z_backendtest_habittable); // Your XML file

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_content_backendtest), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tableLayoutHabits = findViewById(R.id.tableLayoutHabits);
        dbHelper = new HabitDbHelper(this);

        new LoadAndDisplayHabitsTask(this).execute();
    }

    private void addHeadersToTable() {
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.LTGRAY); // Optional: header background
        headerRow.setPadding(0, 8, 0, 8); // Optional: padding

        String[] headers = {"ID", "Name", "Viz", "Description", "Goal"};
        for (String header : headers) {
            TextView textView = new TextView(this);
            textView.setText(header);
            textView.setTypeface(null, Typeface.BOLD);
            textView.setPadding(16, 8, 16, 8); // Cell padding
            textView.setGravity(Gravity.START); // Align text to the start
            headerRow.addView(textView);
        }
        tableLayoutHabits.addView(headerRow);
    }

    private void addDataToTable(List<Habit> habits) {
        if (habits == null || habits.isEmpty()) {
            // Optional: Add a row indicating no data
            TableRow dataRow = new TableRow(this);
            TextView tv = new TextView(this);
            tv.setText("No habits found.");
            tv.setPadding(16, 16, 16, 16);
            TableRow.LayoutParams params = new TableRow.LayoutParams();
            params.span = 5; // Make this TextView span all 5 columns
            tv.setLayoutParams(params);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            dataRow.addView(tv);
            tableLayoutHabits.addView(dataRow);
            return;
        }

        for (Habit habit : habits) {
            TableRow dataRow = new TableRow(this);
            dataRow.setPadding(0, 4, 0, 4);

            // ID
            TextView tvId = new TextView(this);
            tvId.setText(String.valueOf(habit.getId()));
            tvId.setPadding(16, 8, 16, 8);
            tvId.setGravity(Gravity.START);
            dataRow.addView(tvId);

            // Name
            TextView tvName = new TextView(this);
            tvName.setText(habit.getName());
            tvName.setPadding(16, 8, 16, 8);
            tvName.setGravity(Gravity.START);
            // tvName.setMaxWidth(300); // Optional: control max width
            dataRow.addView(tvName);

            // Viz
            TextView tvViz = new TextView(this);
            tvViz.setText(habit.getViz());
            tvViz.setPadding(16, 8, 16, 8);
            tvViz.setGravity(Gravity.START);
            dataRow.addView(tvViz);

            // Description
            TextView tvDescription = new TextView(this);
            tvDescription.setText(habit.getDescription());
            tvDescription.setPadding(16, 8, 16, 8);
            tvDescription.setGravity(Gravity.START);
            // tvDescription.setMaxWidth(500); // Optional
            dataRow.addView(tvDescription);

            // Goal
            TextView tvGoal = new TextView(this);
            tvGoal.setText(habit.getGoal() != null ? habit.getGoal() : "");
            tvGoal.setPadding(16, 8, 16, 8);
            tvGoal.setGravity(Gravity.START);
            // tvGoal.setMaxWidth(500); // Optional
            dataRow.addView(tvGoal);

            tableLayoutHabits.addView(dataRow);

            // Optional: Add a divider line
            View divider = new View(this); // Use the standard Android View
            divider.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.DKGRAY);
            tableLayoutHabits.addView(divider);
        }
    }


    private static class LoadAndDisplayHabitsTask extends AsyncTask<Void, Void, List<Habit>> {
        private WeakReference<BackendTestHabitTableActivity> activityReference;

        LoadAndDisplayHabitsTask(BackendTestHabitTableActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            return activity.dbHelper.getAllHabits();
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.tableLayoutHabits == null) {
                return;
            }

            activity.tableLayoutHabits.removeAllViews(); // Clear previous data if any
            activity.addHeadersToTable(); // Add headers

            if (habits != null) {
                Log.d(TAG, "Habits loaded for TableLayout: " + habits.size());
                activity.addDataToTable(habits);
            } else {
                Log.e(TAG, "Failed to load habits for TableLayout.");
                Toast.makeText(activity, "Failed to load habits.", Toast.LENGTH_SHORT).show();
                activity.addDataToTable(null); // Show "No habits found"
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}