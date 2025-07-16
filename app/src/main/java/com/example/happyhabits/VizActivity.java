package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Switch;
import android.widget.Toast; // Added for error messages

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.HabitScore;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView; // Added
import com.google.android.material.slider.RangeSlider;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale; // Added for SimpleDateFormat consistency

public class VizActivity extends AppCompatActivity {

    private static final String TAG = "VizActivity_DEBUG"; // Consistent TAG for debugging
    public static final String EXTRA_SELECTED_HABIT_NAME = "SELECTED_HABIT_NAME";
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";
    private int preselectedHabitId = -1; // Used in getHabitScores

    private Toolbar toolbar;
    private String selectedHabitName = "Selected Habit";
    private int selectedHabitId = -1;

    private BarChart barChart;
    private LineChart lineChart;
    private RangeSlider chartSlider;
    private HabitDbHelper habitDbHelper;
    private Switch graphLayoutSwitch;
    private ArrayList<HabitScore> habitScores; // Ensure this is initialized before use
    private String startTimeStamp; // Consider initializing or handling null
    private String endTimeStamp;   // Consider initializing or handling null

    private BottomNavigationView bottomNavigationViewViz; // Declare BottomNavigationView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viz);

        // Initialize UI components
        toolbar = findViewById(R.id.toolbar_viz);
        setSupportActionBar(toolbar);

        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        chartSlider = findViewById(R.id.chartSlider);
        graphLayoutSwitch = findViewById(R.id.graphLayoutSwitch);
        bottomNavigationViewViz = findViewById(R.id.bottom_navigation_viz); // Initialize BottomNavigationView

        habitDbHelper = new HabitDbHelper(this);
        habitScores = new ArrayList<>(); // Initialize habitScores to prevent NullPointerException

        // Retrieve Intent Extras for habit name and ID
        Intent intentExtras = getIntent(); // Renamed for clarity
        if (intentExtras != null) {
            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_NAME)) {
                selectedHabitName = intentExtras.getStringExtra(EXTRA_SELECTED_HABIT_NAME);
            } else {
                Log.w(TAG, "No habit name passed to VizActivity. Using default title.");
            }

            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
                selectedHabitId = intentExtras.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1);
                preselectedHabitId = selectedHabitId; // Sync preselectedHabitId
                Log.d(TAG, "Received Habit ID: " + selectedHabitId);
            } else {
                Log.w(TAG, "No habit ID passed to VizActivity. Visualization might not work correctly.");
            }
        } else {
            Log.e(TAG, "Intent was null when starting VizActivity. Cannot retrieve extras.");
        }

        // Setup ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            if (selectedHabitName != null && !selectedHabitName.equals("Selected Habit")) {
                actionBar.setTitle(selectedHabitName + " Data");
            } else {
                actionBar.setTitle("Habit Data");
            }
        } else {
            Log.e(TAG, "ActionBar not found for VizActivity!");
        }

        // Initial data load and chart setup
        // Call getHabitScores AFTER selectedHabitId (and thus preselectedHabitId) is set
        getHabitScores(); // Load scores based on potentially received ID and default time range
        if (habitScores != null && !habitScores.isEmpty()) {
            setupLineChart();
            setupBarChart();
            setupChartSlider(); // Setup slider after scores are loaded
        } else {
            Log.w(TAG, "No habit scores found on initial load. Charts and slider might be empty or default.");
            // Optionally, disable slider or show placeholder if no data
        }
        setupGraphSwitch();


        // Setup Bottom Navigation
        if (bottomNavigationViewViz != null) {
            Log.d(TAG, "onCreate: bottomNavigationViewViz FOUND.");
            // No item is typically pre-selected for VizActivity unless it's a main navigation target
            // If you had a "Visualize" item in your bottom nav, you'd select it here:
            // bottomNavigationViewViz.setSelectedItemId(R.id.navigation_visualize);

            bottomNavigationViewViz.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;
                boolean finishCurrentActivity = false;
                boolean finishAffinityOnHome = false;

                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav (Viz): Home clicked");
                    intent = new Intent(VizActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    finishCurrentActivity = true;
                    finishAffinityOnHome = true;
                } else if (itemId == R.id.navigation_record_data) {
                    Log.d(TAG, "BottomNav (Viz): Record Data clicked");
                    intent = new Intent(VizActivity.this, AddDataActivity.class);
                    if (selectedHabitId != -1) { // Pass current habit ID if available
                        intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    // Decide if VizActivity should finish. Often not, if user might return.
                    // finishCurrentActivity = true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav (Viz): Add Habit clicked");
                    intent = new Intent(VizActivity.this, AddHabitActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    // finishCurrentActivity = true;
                }
                // Add other R.id.navigation_... cases if your menu has more items

                if (intent != null) {
                    try {
                        startActivity(intent);
                        if (finishAffinityOnHome) {
                            finishAffinity(); // Clear task stack for Home
                        } else if (finishCurrentActivity) {
                            finish();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start activity from BottomNav (Viz) for itemId: " + item.getTitle(), e);
                        Toast.makeText(VizActivity.this, "Error opening " + item.getTitle(), Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            });
        } else {
            Log.e(TAG, "onCreate: bottomNavigationViewViz is NULL. Check layout ID 'bottom_navigation_viz'.");
        }

        Log.d(TAG, "VizActivity onCreate completed. Toolbar set. Habit Name: " + selectedHabitName + ", Habit ID: " + selectedHabitId);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.viz_toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == android.R.id.home) {
            Log.d(TAG, "Up button (back arrow) clicked. Navigating to AddDataActivity or finishing.");
            // Standard behavior for 'up' is often to finish the current activity.
            // If VizActivity was always launched from AddDataActivity and you want to return there with state:
            /*
            Intent addDataIntent = new Intent(VizActivity.this, AddDataActivity.class);
            if (selectedHabitId != -1) {
                addDataIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
            }
            addDataIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(addDataIntent);
            */
            finish(); // Simplest 'up' behavior: close current activity
            return true;
        } else if (itemId == R.id.action_home_viz) {
            Log.d(TAG, "Toolbar Home icon clicked. Navigating to HomeActivity.");
            Intent homeIntent = new Intent(VizActivity.this, HomeActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void getHabitScores() {
        // preselectedHabitId should be set in onCreate from intent extras
        // startTimeStamp and endTimeStamp might be null initially (load all) or set by slider
        if (habitDbHelper != null) {
            habitScores = habitDbHelper.getHabitScoresByHabitIdAndTimeRange(preselectedHabitId, startTimeStamp, endTimeStamp);
            if (habitScores == null) {
                habitScores = new ArrayList<>(); // Ensure not null
                Log.w(TAG, "getHabitScores: habitDbHelper returned null, initialized to empty list.");
            } else {
                Log.d(TAG, "getHabitScores: Loaded " + habitScores.size() + " scores for habit ID " + preselectedHabitId + " between " + startTimeStamp + " and " + endTimeStamp);
            }
        } else {
            habitScores = new ArrayList<>();
            Log.e(TAG, "getHabitScores: habitDbHelper is null!");
        }
    }

    private void setupBarChart() {
        if (barChart == null || habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupBarChart: BarChart or habitScores null/empty. Skipping setup.");
            if(barChart != null) barChart.clear(); // Clear chart if it exists but no data
            return;
        }
        try {
            ArrayList<String> timeStampsFormatted = new ArrayList<>();
            ArrayList<BarEntry> entries = new ArrayList<>();

            for (int i = 0; i < habitScores.size(); i++) {
                HabitScore score = habitScores.get(i);
                if (score != null) {
                    entries.add(new BarEntry(i, score.getScore()));
                    timeStampsFormatted.add(dateFormatter(score.getTimestamp()));
                }
            }

            if (entries.isEmpty()) {
                Log.w(TAG, "setupBarChart: No valid entries to display.");
                barChart.clear();
                return;
            }

            BarDataSet dataSet = new BarDataSet(entries, selectedHabitName + " Scores"); // Dynamic label
            BarData barData = new BarData(dataSet);
            barData.setBarWidth(0.9f);

            XAxis xAxis = barChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(timeStampsFormatted.size(), false); // force labels if space allows
            xAxis.setDrawGridLines(false);

            barChart.setData(barData);
            barChart.setFitBars(true);
            barChart.getDescription().setEnabled(false);
            barChart.animateY(1000);
            barChart.invalidate(); // Refresh chart
        } catch (Exception e) {
            Log.e(TAG, "Error setting up BarChart", e);
            // Consider throwing a RuntimeException only if it's truly unrecoverable
            // throw new RuntimeException(e);
        }
    }

    private void setupLineChart() {
        if (lineChart == null || habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupLineChart: LineChart or habitScores null/empty. Skipping setup.");
            if(lineChart != null) lineChart.clear();
            return;
        }
        try {
            ArrayList<String> timeStampsFormatted = new ArrayList<>();
            ArrayList<Entry> entries = new ArrayList<>();

            for (int i = 0; i < habitScores.size(); i++) {
                HabitScore score = habitScores.get(i);
                if (score != null) {
                    entries.add(new Entry(i, score.getScore()));
                    timeStampsFormatted.add(dateFormatter(score.getTimestamp()));
                }
            }

            if (entries.isEmpty()) {
                Log.w(TAG, "setupLineChart: No valid entries to display.");
                lineChart.clear();
                return;
            }

            LineDataSet dataSet = new LineDataSet(entries, selectedHabitName + " Scores"); // Dynamic label
            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            XAxis xAxis = lineChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(timeStampsFormatted.size(), false); // force labels
            xAxis.setDrawGridLines(false);

            lineChart.getDescription().setEnabled(false);
            lineChart.animateY(1000);
            lineChart.invalidate(); // Refresh chart
        } catch (Exception e) {
            Log.e(TAG, "Error setting up LineChart", e);
        }
    }

    private void setupGraphSwitch() {
        if (graphLayoutSwitch == null) return;
        graphLayoutSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) { // Assuming isChecked = true means Bar Chart
                if (barChart != null) barChart.setVisibility(View.VISIBLE);
                if (lineChart != null) lineChart.setVisibility(View.GONE);
            } else { // Bar Chart is GONE, Line Chart is VISIBLE
                if (barChart != null) barChart.setVisibility(View.GONE);
                if (lineChart != null) lineChart.setVisibility(View.VISIBLE);
            }
        });
        // Set initial state based on switch preference or default
        if (graphLayoutSwitch.isChecked()) {
            if (barChart != null) barChart.setVisibility(View.VISIBLE);
            if (lineChart != null) lineChart.setVisibility(View.GONE);
        } else {
            if (barChart != null) barChart.setVisibility(View.GONE);
            if (lineChart != null) lineChart.setVisibility(View.VISIBLE);
        }
    }

    private void setupChartSlider() {
        if (chartSlider == null || habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupChartSlider: Slider or habitScores null/empty. Skipping setup.");
            if(chartSlider != null) { // Disable slider if no data
                chartSlider.setEnabled(false);
                chartSlider.setValues(0f,0f); // Reset values
            }
            return;
        }
        if (chartSlider != null) chartSlider.setEnabled(true);

        try {
            // final to be accessible in lambda
            final ArrayList<String> rawTimeStamps = new ArrayList<>();
            final ArrayList<String> formattedTimeStamps = new ArrayList<>();

            for (HabitScore score : habitScores) {
                if (score != null) {
                    rawTimeStamps.add(score.getTimestamp());
                    formattedTimeStamps.add(dateFormatter(score.getTimestamp())); // Use for display
                }
            }

            if (rawTimeStamps.isEmpty()) {
                Log.w(TAG, "setupChartSlider: No raw timestamps to set up slider.");
                chartSlider.setEnabled(false);
                chartSlider.setValues(0f,0f);
                return;
            }

            // Slider values are 0-indexed based on the number of data points
            chartSlider.setValueFrom(0f); // Start from the first item (index 0)
            chartSlider.setValueTo((float) rawTimeStamps.size() - 1); // Go to the last item (index size-1)
            // Ensure step size is 1 for discrete items
            chartSlider.setStepSize(1f);

            // Set initial range to cover all data points if possible
            // Ensure values are within [valueFrom, valueTo]
            float initialStart = 0f;
            float initialEnd = Math.max(0f, (float) rawTimeStamps.size() - 1); // Ensure end is not < start
            chartSlider.setValues(initialStart, initialEnd);


            // Update global start/end timestamps based on initial slider values
            // This is important for the first call to getHabitScores if no specific range is defined yet.
            if (!rawTimeStamps.isEmpty()) {
                int initialStartIndex = Math.round(initialStart);
                int initialEndIndex = Math.round(initialEnd);
                if (initialStartIndex < rawTimeStamps.size() && initialEndIndex < rawTimeStamps.size() && initialStartIndex <= initialEndIndex) {
                    startTimeStamp = rawTimeStamps.get(initialStartIndex);
                    endTimeStamp = rawTimeStamps.get(initialEndIndex);
                }
            }


            chartSlider.setLabelFormatter(value -> {
                int index = Math.round(value);
                // Use formattedTimeStamps for display labels
                if (index >= 0 && index < formattedTimeStamps.size()) {
                    return formattedTimeStamps.get(index);
                }
                return "";
            });

            chartSlider.addOnChangeListener((slider, value, fromUser) -> {
                if (!fromUser) return;

                List<Float> values = slider.getValues();
                int startIndex = Math.round(values.get(0));
                int endIndex = Math.round(values.get(1));

                // Ensure indices are valid for rawTimeStamps
                if (startIndex >= 0 && startIndex < rawTimeStamps.size() &&
                        endIndex >= 0 && endIndex < rawTimeStamps.size() && startIndex <= endIndex) {

                    startTimeStamp = rawTimeStamps.get(startIndex);
                    endTimeStamp = rawTimeStamps.get(endIndex);

                    Log.d(TAG, "Slider changed: StartIndex=" + startIndex + ", EndIndex=" + endIndex +
                            " -> StartTime=" + startTimeStamp + ", EndTime=" + endTimeStamp);

                    getHabitScores(); // Reload scores for the new time range
                    setupLineChart(); // Redraw charts
                    setupBarChart();
                } else {
                    Log.w(TAG, "Slider change resulted in invalid indices: Start=" + startIndex + ", End=" + endIndex + " for size " + rawTimeStamps.size());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up ChartSlider", e);
        }
    }

    private String dateFormatter(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return "N/A";
        }
        try {
            // Assuming input timestamp is "yyyy-MM-dd HH:mm:ss"
            SimpleDateFormat inputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inputSdf.parse(timestamp);

            // Output format "MM/dd"
            SimpleDateFormat outputSdf = new SimpleDateFormat("MM/dd", Locale.getDefault());
            if (date != null) {
                return outputSdf.format(date);
            }
        } catch (ParseException e) {
            Log.e(TAG, "dateFormatter: Error parsing date: " + timestamp, e);
            // Fallback to returning a portion of the timestamp if parsing fails
            if (timestamp.length() >= 10) {
                return timestamp.substring(5, 10); // Attempt to get MM-dd part
            }
        }
        return timestamp; // Fallback to original if all else fails or if already formatted
    }
}
