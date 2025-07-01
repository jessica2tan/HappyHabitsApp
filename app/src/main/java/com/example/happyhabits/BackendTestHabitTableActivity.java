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

import com.example.happyhabits.database.HabitContract; // Make sure this import is correct
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.HabitScore; // Ensure HabitScore model exists

import java.lang.ref.WeakReference;
import java.util.List;

public class BackendTestHabitTableActivity extends AppCompatActivity {

    private static final String TAG = "NAV_DEBUG_SCORES";
    private TableLayout tableLayoutScores;
    private HabitDbHelper dbHelper;
    private Button buttonNavigateToAddHabit;
    private Button buttonNavigateToAddDataScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Ensure you have a layout file that this activity will use.
        // If it's still named activity_z_backendtest_habittable.xml, that's fine,
        // but the TableLayout within it should ideally have the ID @+id/tableLayoutScores
        setContentView(R.layout.activity_z_backendtest_habittable);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_content_backendtest), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Make sure the ID in your XML layout is "tableLayoutScores"
        tableLayoutScores = findViewById(R.id.tableLayoutScores);
        if (tableLayoutScores == null) {
            Log.e(TAG, "onCreate: tableLayoutScores is NULL. Check your XML ID (should be R.id.tableLayoutScores).");
            Toast.makeText(this, "Error: Score table layout not found.", Toast.LENGTH_LONG).show();
            // Consider finishing the activity or disabling functionality if the table isn't found
            // finish();
            // return;
        }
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

        new LoadAndDisplayScoresTask(this).execute();
    }

    private void refreshScoreTable() {
        if (tableLayoutScores != null) { // Add null check before operating
            new LoadAndDisplayScoresTask(this).execute();
        } else {
            Log.e(TAG, "refreshScoreTable: tableLayoutScores is null. Cannot refresh.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "BackendTest: onResume called, refreshing score table.");
        refreshScoreTable();
    }

    private void addScoreHeadersToTable() {
        if (tableLayoutScores == null) {
            Log.e(TAG, "addScoreHeadersToTable: tableLayoutScores is null. Cannot add headers.");
            return;
        }
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.LTGRAY);
        headerRow.setPadding(0, 8, 0, 8);

        // Headers for the Score Table
        String[] headers = {"Score ID", "Habit ID", "Habit Name", "Score", "Explanation", "Timestamp"};
        for (String header : headers) {
            TextView textView = new TextView(this);
            textView.setText(header);
            textView.setTypeface(null, Typeface.BOLD);
            textView.setPadding(16, 8, 16, 8);
            textView.setGravity(Gravity.START);
            headerRow.addView(textView);
        }
        tableLayoutScores.addView(headerRow);
    }

    private void addScoreDataToTable(List<HabitScore> scores) {
        if (tableLayoutScores == null) {
            Log.e(TAG, "addScoreDataToTable: tableLayoutScores is null. Cannot add data.");
            return;
        }
        if (scores == null || scores.isEmpty()) {
            TableRow dataRow = new TableRow(this);
            TextView tv = new TextView(this);
            tv.setText("No scores found.");
            tv.setPadding(16, 16, 16, 16);
            TableRow.LayoutParams params = new TableRow.LayoutParams();
            params.span = 6; // Match the number of headers
            tv.setLayoutParams(params);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            dataRow.addView(tv);
            tableLayoutScores.addView(dataRow);
            return;
        }

        for (HabitScore score : scores) {
            TableRow dataRow = new TableRow(this);
            dataRow.setPadding(0, 4, 0, 4);
            dataRow.setGravity(Gravity.CENTER_VERTICAL);

            addCellToRow(dataRow, String.valueOf(score.getScoreId()));
            addCellToRow(dataRow, String.valueOf(score.getHabitIdFk()));
            addCellToRow(dataRow, score.getHabitName() != null ? score.getHabitName() : "N/A");
            addCellToRow(dataRow, String.valueOf(score.getScore()));
            addCellToRow(dataRow, score.getExplanation() != null ? score.getExplanation() : "");
            addCellToRow(dataRow, score.getTimestamp() != null ? score.getTimestamp() : "N/A");

            tableLayoutScores.addView(dataRow);

            View divider = new View(this);
            TableRow.LayoutParams dividerParams = new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 2);
            dividerParams.span = 6; // Match the number of headers
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(Color.parseColor("#D3D3D3"));
            tableLayoutScores.addView(divider);
        }
    }

    private void addCellToRow(TableRow dataRow, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(16, 8, 16, 8);
        textView.setGravity(Gravity.START);
        dataRow.addView(textView);
    }

    private static class LoadAndDisplayScoresTask extends AsyncTask<Void, Void, List<HabitScore>> {
        private WeakReference<BackendTestHabitTableActivity> activityReference;
        private static final String ASYNC_TAG = "NAV_DEBUG_ScoresTask";

        LoadAndDisplayScoresTask(BackendTestHabitTableActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<HabitScore> doInBackground(Void... voids) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.w(ASYNC_TAG, "LoadScores: Activity or dbHelper null or finishing in doInBackground.");
                return null;
            }
            Log.d(ASYNC_TAG, "LoadScores: doInBackground - Loading all scores.");
            // This is where dbHelper.getAllScores() is called.
            // Ensure getAllScores() is correctly implemented in HabitDbHelper
            return activity.dbHelper.getAllScores();
        }

        @Override
        protected void onPostExecute(List<HabitScore> scores) {
            BackendTestHabitTableActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.tableLayoutScores == null) {
                Log.w(ASYNC_TAG, "LoadScores: Activity or tableLayoutScores null or finishing in onPostExecute.");
                return;
            }

            Log.d(ASYNC_TAG, "LoadScores: onPostExecute - Clearing and adding headers for scores.");
            activity.tableLayoutScores.removeAllViews();
            activity.addScoreHeadersToTable();

            if (scores != null) {
                Log.d(ASYNC_TAG, "LoadScores: Scores loaded for TableLayout: " + scores.size());
                activity.addScoreDataToTable(scores);
            } else {
                Log.e(ASYNC_TAG, "LoadScores: Failed to load scores for TableLayout.");
                if (activity.getApplicationContext() != null) { // Check context before Toast
                    Toast.makeText(activity, "Failed to load scores.", Toast.LENGTH_SHORT).show();
                }
                activity.addScoreDataToTable(null); // Display "No scores found"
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