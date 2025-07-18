package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView; // Added for displaying messages
import android.widget.Toast;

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
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.slider.RangeSlider;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VizActivity extends AppCompatActivity {

    private static final String TAG = "VizActivity_DEBUG";
    // Ensure these EXTRA keys are EXACTLY the same as used in AddDataActivity
    public static final String EXTRA_SELECTED_HABIT_NAME = "SELECTED_HABIT_NAME"; // Or "com.example.happyhabits.SELECTED_HABIT_NAME"
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";     // Or "com.example.happyhabits.SELECTED_HABIT_ID"

    // Changed to long to match typical database ID types
    private long preselectedHabitId = -1L;

    private Toolbar toolbar;
    private String selectedHabitName = "Selected Habit"; // Default name
    private long selectedHabitId = -1L; // Changed to long, default to -1L

    private BarChart barChart;
    private LineChart lineChart;
    private RangeSlider chartSlider;
    private HabitDbHelper habitDbHelper;
    private Switch graphLayoutSwitch;
    private ArrayList<HabitScore> habitScores;
    private String startTimeStamp;
    private String endTimeStamp;
    private TextView textViewNoData; // For displaying "No chart data available"

    private BottomNavigationView bottomNavigationViewViz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viz);
        Log.d(TAG, "onCreate: Activity started.");

        // Initialize UI components
        toolbar = findViewById(R.id.toolbar_viz);
        setSupportActionBar(toolbar);

        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        chartSlider = findViewById(R.id.chartSlider);
        graphLayoutSwitch = findViewById(R.id.graphLayoutSwitch);
        bottomNavigationViewViz = findViewById(R.id.bottom_navigation_viz);
        textViewNoData = findViewById(R.id.textViewNoData); // Make sure you have this TextView in your activity_viz.xml

        // Ensure textViewNoData is initialized and its visibility is managed
        if (textViewNoData == null) {
            Log.e(TAG, "onCreate: textViewNoData is NULL. Check layout ID 'textViewNoData'.");
            // As a fallback, create it programmatically if necessary, though layout is preferred
        } else {
            textViewNoData.setVisibility(View.GONE); // Initially hide it
        }


        habitDbHelper = new HabitDbHelper(this);
        habitScores = new ArrayList<>();

        // Retrieve Intent Extras for habit name and ID
        Intent intentExtras = getIntent();
        if (intentExtras != null) {
            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_NAME)) {
                selectedHabitName = intentExtras.getStringExtra(EXTRA_SELECTED_HABIT_NAME);
            } else {
                Log.w(TAG, "No habit name passed to VizActivity. Using default title '" + selectedHabitName + "'.");
            }

            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
                // *** CRUCIAL: Use getLongExtra if AddDataActivity sends a long ***
                selectedHabitId = intentExtras.getLongExtra(EXTRA_SELECTED_HABIT_ID, -1L);
                preselectedHabitId = selectedHabitId; // Sync preselectedHabitId
                Log.d(TAG, "Received Habit ID: " + selectedHabitId + ", Habit Name: " + selectedHabitName);
            } else {
                Log.w(TAG, "No habit ID passed to VizActivity. Visualization might not work correctly. selectedHabitId remains " + selectedHabitId);
                // If ID is essential, you might want to finish or show an error
                Toast.makeText(this, "Habit ID not provided.", Toast.LENGTH_LONG).show();
                // finish(); // Consider if this is appropriate
            }
        } else {
            Log.e(TAG, "Intent was null when starting VizActivity. Cannot retrieve extras.");
            Toast.makeText(this, "Error: Could not load habit data.", Toast.LENGTH_LONG).show();
            // finish(); // Consider if this is appropriate
        }

        // Setup ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            if (selectedHabitName != null && !selectedHabitName.equals("Selected Habit") && !selectedHabitName.isEmpty()) {
                actionBar.setTitle(selectedHabitName + " Data");
            } else if (selectedHabitId != -1L) {
                actionBar.setTitle("Data for Habit ID: " + selectedHabitId); // Fallback if name is missing but ID is present
            }
            else {
                actionBar.setTitle("Habit Data");
            }
        } else {
            Log.e(TAG, "ActionBar not found for VizActivity!");
        }

        // Initial data load and chart setup
        if (selectedHabitId != -1L) { // Only attempt to load scores if a valid ID was received
            Log.d(TAG, "Proceeding to load scores for habit ID: " + preselectedHabitId);
            getHabitScores(); // Load scores based on potentially received ID and default time range

            if (habitScores != null && !habitScores.isEmpty()) {
                Log.d(TAG, "Scores loaded. Count: " + habitScores.size() + ". Setting up charts.");
                if (textViewNoData != null) textViewNoData.setVisibility(View.GONE);
                if (barChart != null) barChart.setVisibility(View.VISIBLE); // Ensure charts are visible
                if (lineChart != null) lineChart.setVisibility(View.VISIBLE); // Will be managed by switch

                setupLineChart();
                setupBarChart();
                setupChartSlider();
            } else {
                Log.w(TAG, "No habit scores found for ID " + preselectedHabitId + " or list is empty. Displaying 'No data' message.");
                displayNoDataMessage();
            }
        } else {
            Log.e(TAG, "Cannot load scores: selectedHabitId is -1L. Displaying 'No data' message.");
            displayNoDataMessage(); // Display message if no valid ID to load data for
        }
        setupGraphSwitch(); // Setup switch regardless of data to allow toggling even if charts are empty

        setupBottomNavigation(); // Encapsulated bottom navigation setup

        Log.d(TAG, "VizActivity onCreate completed. Toolbar set. Habit Name: " + selectedHabitName + ", Habit ID: " + selectedHabitId);
    }

    private void displayNoDataMessage() {
        if (textViewNoData != null) {
            textViewNoData.setText("No chart data available for " + (selectedHabitName.equals("Selected Habit") ? "the selected habit" : "'" + selectedHabitName + "'"));
            textViewNoData.setVisibility(View.VISIBLE);
        }
        if (barChart != null) barChart.clear(); barChart.setVisibility(View.GONE);
        if (lineChart != null) lineChart.clear(); lineChart.setVisibility(View.GONE);
        if (chartSlider != null) {
            chartSlider.setEnabled(false);
            // chartSlider.setVisibility(View.GONE); // Optionally hide slider
        }
        Log.d(TAG, "displayNoDataMessage: Charts cleared and 'No data' message shown.");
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
            Log.d(TAG, "Up button (back arrow) clicked.");
            // Navigate back to AddDataActivity, passing the current habit ID
            // so it can re-select it in the spinner if needed.
            Intent addDataIntent = new Intent(VizActivity.this, AddDataActivity.class);
            if (selectedHabitId != -1L) { // Pass current habit ID if available
                // Ensure AddDataActivity.EXTRA_SELECTED_HABIT_ID is the correct key
                addDataIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
            }
            // FLAG_ACTIVITY_CLEAR_TOP and FLAG_ACTIVITY_SINGLE_TOP will bring an existing AddDataActivity
            // to the front if it's already in the task stack, or create a new one.
            addDataIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(addDataIntent);
            finish(); // Finish VizActivity
            return true;
        } else if (itemId == R.id.action_home_viz) {
            Log.d(TAG, "Toolbar Home icon clicked. Navigating to HomeActivity.");
            Intent homeIntent = new Intent(VizActivity.this, HomeActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finishAffinity(); // Finishes this activity and all activities immediately below it in the current task that have the same affinity.
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void getHabitScores() {
        Log.d(TAG, "getHabitScores called for habit ID (long): " + preselectedHabitId +
                ", Start: " + startTimeStamp + ", End: " + endTimeStamp);

        if (habitDbHelper == null) {
            Log.e(TAG, "getHabitScores: habitDbHelper is null! Cannot fetch scores.");
            habitScores = new ArrayList<>(); // Initialize to empty
            return; // Exit early
        }

        if (preselectedHabitId == -1L) {
            Log.e(TAG, "getHabitScores: preselectedHabitId is -1L (invalid). Cannot fetch scores.");
            habitScores = new ArrayList<>(); // Initialize to empty
            return; // Exit early
        }

        // --- Option 2: Casting long to int with safety check ---
        int habitIdAsInt;
        if (preselectedHabitId > Integer.MAX_VALUE || preselectedHabitId < Integer.MIN_VALUE) {
            Log.e(TAG, "getHabitScores: CRITICAL - preselectedHabitId (" + preselectedHabitId +
                    ") is out of Integer range. Cannot safely cast to int. Fetching no scores.");
            Toast.makeText(this, "Error: Habit ID is too large to process.", Toast.LENGTH_LONG).show();
            habitScores = new ArrayList<>(); // Initialize to empty to prevent further errors
        } else {
            habitIdAsInt = (int) preselectedHabitId; // Perform the cast
            Log.d(TAG, "getHabitScores: Attempting to fetch scores with habit ID (casted to int): " + habitIdAsInt);
            try {
                // Assuming getHabitScoresByHabitIdAndTimeRange expects an int for the ID
                habitScores = habitDbHelper.getHabitScoresByHabitIdAndTimeRange(habitIdAsInt, startTimeStamp, endTimeStamp);
            } catch (Exception e) {
                Log.e(TAG, "getHabitScores: Exception while calling DB helper for ID " + habitIdAsInt, e);
                habitScores = new ArrayList<>(); // Ensure habitScores is not null on exception
            }

            if (habitScores == null) {
                habitScores = new ArrayList<>(); // Ensure not null if DB helper returns null
                Log.w(TAG, "getHabitScores: habitDbHelper returned null, initialized to empty list for ID (int): " + habitIdAsInt);
            } else if (habitScores.isEmpty()) {
                Log.w(TAG, "getHabitScores: Loaded 0 scores for habit ID (int): " + habitIdAsInt +
                        " between " + startTimeStamp + " and " + endTimeStamp);
            } else {
                Log.d(TAG, "getHabitScores: Loaded " + habitScores.size() + " scores for habit ID (int): " + habitIdAsInt +
                        " between " + startTimeStamp + " and " + endTimeStamp);
                // Optional: Sort scores by timestamp if they might not be ordered from the DB
                try {
                    Collections.sort(habitScores, Comparator.comparing(HabitScore::getTimestamp));
                    for (HabitScore score : habitScores) {
                        if (score != null) {
                            Log.d(TAG, "Score Detail: Timestamp=" + score.getTimestamp() + ", Value=" + score.getScore());
                        } else {
                            Log.w(TAG, "Score Detail: Encountered a null HabitScore object in the list.");
                        }
                    }
                } catch (NullPointerException e) {
                    Log.e(TAG, "getHabitScores: NullPointerException during sorting or logging scores. One of the scores or its timestamp might be null.", e);
                    // Depending on desired behavior, you might want to clear habitScores or handle this more gracefully
                }
            }
        }
        // At this point, habitScores is guaranteed to be non-null (either populated or an empty list)
    }


    private void setupBarChart() {
        if (barChart == null) {
            Log.e(TAG, "setupBarChart: BarChart view is null. Skipping setup.");
            return;
        }
        if (habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupBarChart: habitScores null/empty. Clearing chart.");
            barChart.clear(); // Clear chart if it exists but no data
            barChart.invalidate(); // Refresh to show "No chart data available" or similar
            // textViewNoData is handled by displayNoDataMessage or its absence
            return;
        }

        Log.d(TAG, "setupBarChart: Setting up with " + habitScores.size() + " scores.");
        try {
            ArrayList<String> timeStampsFormatted = new ArrayList<>();
            ArrayList<BarEntry> entries = new ArrayList<>();

            for (int i = 0; i < habitScores.size(); i++) {
                HabitScore score = habitScores.get(i);
                if (score != null) {
                    entries.add(new BarEntry(i, score.getScore())); // X value is index, Y value is score
                    timeStampsFormatted.add(dateFormatter(score.getTimestamp()));
                    Log.d(TAG, "BarChart Entry: Index=" + i + ", Score=" + score.getScore() + ", Timestamp=" + score.getTimestamp());
                } else {
                    Log.w(TAG, "setupBarChart: Found null HabitScore at index " + i);
                }
            }

            if (entries.isEmpty()) {
                Log.w(TAG, "setupBarChart: No valid BarEntry objects created. Clearing chart.");
                barChart.clear();
                barChart.invalidate();
                return;
            }

            BarDataSet dataSet = new BarDataSet(entries, selectedHabitName + " Scores");
            // Add styling to dataset (colors, etc.) if desired
            // dataSet.setColor(ContextCompat.getColor(this, R.color.your_bar_color));
            // dataSet.setValueTextColor(ContextCompat.getColor(this, R.color.your_text_color));
            dataSet.setValueTextSize(10f);

            BarData barData = new BarData(dataSet);
            barData.setBarWidth(0.9f);

            XAxis xAxis = barChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f); // Only show integer values on X-axis
            xAxis.setLabelCount(Math.min(timeStampsFormatted.size(), 7), false); // Show reasonable number of labels, force false
            xAxis.setDrawGridLines(false);
            // xAxis.setLabelRotationAngle(-45); // Rotate labels if they overlap

            barChart.setData(barData);
            barChart.setFitBars(true); // make the x-axis fit exactly all bars
            barChart.getDescription().setEnabled(false); // No description text
            barChart.getLegend().setEnabled(true); // Show legend
            barChart.animateY(1000); // Animate bars appearing
            barChart.setDrawValueAboveBar(true);
            barChart.setTouchEnabled(true);
            barChart.setDragEnabled(true);
            barChart.setScaleEnabled(true);
            barChart.setPinchZoom(true);

            barChart.invalidate(); // Refresh chart
            Log.d(TAG, "setupBarChart: BarChart setup complete and invalidated.");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up BarChart", e);
            barChart.clear(); // Clear on error
            barChart.invalidate();
        }
    }

    private void setupLineChart() {
        if (lineChart == null) {
            Log.e(TAG, "setupLineChart: LineChart view is null. Skipping setup.");
            return;
        }
        if (habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupLineChart: habitScores null/empty. Clearing chart.");
            lineChart.clear();
            lineChart.invalidate();
            return;
        }
        Log.d(TAG, "setupLineChart: Setting up with " + habitScores.size() + " scores.");
        try {
            ArrayList<String> timeStampsFormatted = new ArrayList<>();
            ArrayList<Entry> entries = new ArrayList<>(); // Use MPAndroidChart Entry

            for (int i = 0; i < habitScores.size(); i++) {
                HabitScore score = habitScores.get(i);
                if (score != null) {
                    entries.add(new Entry(i, score.getScore())); // X value is index, Y value is score
                    timeStampsFormatted.add(dateFormatter(score.getTimestamp()));
                    Log.d(TAG, "LineChart Entry: Index=" + i + ", Score=" + score.getScore() + ", Timestamp=" + score.getTimestamp());
                } else {
                    Log.w(TAG, "setupLineChart: Found null HabitScore at index " + i);
                }
            }

            if (entries.isEmpty()) {
                Log.w(TAG, "setupLineChart: No valid Entry objects created. Clearing chart.");
                lineChart.clear();
                lineChart.invalidate();
                return;
            }

            LineDataSet dataSet = new LineDataSet(entries, selectedHabitName + " Scores");
            // dataSet.setColor(ContextCompat.getColor(this, R.color.your_line_color));
            // dataSet.setValueTextColor(ContextCompat.getColor(this, R.color.your_text_color));
            dataSet.setLineWidth(2f);
            dataSet.setCircleRadius(4f);
            dataSet.setDrawCircleHole(false);
            // dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Makes the line smooth
            dataSet.setValueTextSize(10f);


            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            XAxis xAxis = lineChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(Math.min(timeStampsFormatted.size(), 7), false);
            xAxis.setDrawGridLines(false);
            // xAxis.setLabelRotationAngle(-45);

            lineChart.getDescription().setEnabled(false);
            lineChart.getLegend().setEnabled(true);
            lineChart.animateX(1000); // Animate line drawing
            lineChart.setTouchEnabled(true);
            lineChart.setDragEnabled(true);
            lineChart.setScaleEnabled(true);
            lineChart.setPinchZoom(true);

            lineChart.invalidate(); // Refresh chart
            Log.d(TAG, "setupLineChart: LineChart setup complete and invalidated.");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up LineChart", e);
            lineChart.clear();
            lineChart.invalidate();
        }
    }

    private void setupGraphSwitch() {
        if (graphLayoutSwitch == null) {
            Log.e(TAG, "setupGraphSwitch: graphLayoutSwitch is null.");
            return;
        }
        graphLayoutSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // isChecked = true means Bar Chart (based on typical switch usage where "on" is primary)
            // If you want isChecked = true to be Line Chart, swap the logic.
            Log.d(TAG, "Graph switch toggled. isChecked (Bar Chart Visible): " + isChecked);
            if (isChecked) {
                if (barChart != null) barChart.setVisibility(View.VISIBLE);
                if (lineChart != null) lineChart.setVisibility(View.GONE);
            } else { // Line Chart Visible
                if (barChart != null) barChart.setVisibility(View.GONE);
                if (lineChart != null) lineChart.setVisibility(View.VISIBLE);
            }
        });
        // Set initial state based on switch preference or default (e.g., show line chart by default)
        // Let's default to Line Chart (switch OFF)
        graphLayoutSwitch.setChecked(false); // Ensure this triggers the listener or manually set visibility
        if (lineChart != null) lineChart.setVisibility(View.VISIBLE);
        if (barChart != null) barChart.setVisibility(View.GONE);
        Log.d(TAG, "setupGraphSwitch: Initial state set. Bar visible: " + (barChart != null && barChart.getVisibility() == View.VISIBLE));
    }


    private void setupChartSlider() {
        if (chartSlider == null) {
            Log.e(TAG, "setupChartSlider: chartSlider is null.");
            return;
        }
        if (habitScores == null || habitScores.isEmpty()) {
            Log.w(TAG, "setupChartSlider: habitScores null/empty. Disabling slider.");
            chartSlider.setEnabled(false);
            chartSlider.setValues(0f, 0f); // Reset values
            return;
        }

        Log.d(TAG, "setupChartSlider: Setting up with " + habitScores.size() + " scores.");
        chartSlider.setEnabled(true);

        try {
            final ArrayList<String> rawTimeStamps = new ArrayList<>();
            final ArrayList<String> formattedTimeStampsForSliderLabel = new ArrayList<>();

            // Populate from the currently loaded (and potentially sorted) habitScores
            for (HabitScore score : habitScores) {
                if (score != null && score.getTimestamp() != null) {
                    rawTimeStamps.add(score.getTimestamp());
                    formattedTimeStampsForSliderLabel.add(dateFormatter(score.getTimestamp()));
                }
            }

            if (rawTimeStamps.isEmpty()) {
                Log.w(TAG, "setupChartSlider: No raw timestamps after processing habitScores. Disabling slider.");
                chartSlider.setEnabled(false);
                chartSlider.setValues(0f, 0f);
                return;
            }

            chartSlider.setValueFrom(0f);
            chartSlider.setValueTo(Math.max(0f, (float) rawTimeStamps.size() - 1));
            chartSlider.setStepSize(1f);

            float initialStartSlider = 0f;
            float initialEndSlider = Math.max(0f, (float) rawTimeStamps.size() - 1);
            chartSlider.setValues(initialStartSlider, initialEndSlider);
            Log.d(TAG, "Slider initial values set: " + initialStartSlider + " to " + initialEndSlider);


            // Set global startTimeStamp and endTimeStamp based on the initial full range of loaded scores.
            // This is for the *first* load before slider interaction.
            // If they are already set (e.g. by a previous slider interaction that led to a reload),
            // this might override them, which is generally fine if we want the slider to reflect the current full dataset.
            if (!rawTimeStamps.isEmpty()) {
                // Set startTimeStamp and endTimeStamp for the *initial* full data load.
                // The getHabitScores called in onCreate already uses these if they are null (meaning load all)
                // or if they were set by a previous slider action.
                // Here, we ensure they are set for the first display of all data.
                if (startTimeStamp == null && !rawTimeStamps.isEmpty()) { // Only if not already set by a filter
                    startTimeStamp = rawTimeStamps.get(0);
                }
                if (endTimeStamp == null && !rawTimeStamps.isEmpty()) { // Only if not already set by a filter
                    endTimeStamp = rawTimeStamps.get(rawTimeStamps.size() -1);
                }
                Log.d(TAG, "Initial global timestamps for data range: Start=" + startTimeStamp + ", End=" + endTimeStamp);
            }


            chartSlider.setLabelFormatter(value -> {
                int index = Math.round(value);
                if (index >= 0 && index < formattedTimeStampsForSliderLabel.size()) {
                    return formattedTimeStampsForSliderLabel.get(index);
                }
                return "";
            });

            chartSlider.addOnChangeListener((slider, value, fromUser) -> {
                if (!fromUser) return;

                List<Float> values = slider.getValues();
                int startIndex = Math.round(values.get(0));
                int endIndex = Math.round(values.get(1));

                if (startIndex >= 0 && startIndex < rawTimeStamps.size() &&
                        endIndex >= 0 && endIndex < rawTimeStamps.size() && startIndex <= endIndex) {

                    // Update global timestamps based on slider
                    startTimeStamp = rawTimeStamps.get(startIndex);
                    endTimeStamp = rawTimeStamps.get(endIndex);

                    Log.d(TAG, "Slider changed: StartIndex=" + startIndex + ", EndIndex=" + endIndex +
                            " -> New Time Range: Start=" + startTimeStamp + ", End=" + endTimeStamp);

                    getHabitScores(); // Reload scores for the new time range

                    // After reloading scores, the charts need to be updated.
                    // Also, the slider might need to be reconfigured if the number of data points changes,
                    // but for a simple filter, we usually just update the charts.
                    if (habitScores != null && !habitScores.isEmpty()) {
                        if (textViewNoData != null) textViewNoData.setVisibility(View.GONE);
                        if (barChart != null) barChart.setVisibility(View.VISIBLE); // Or as per switch
                        if (lineChart != null) lineChart.setVisibility(View.VISIBLE); // Or as per switch
                        setupLineChart();
                        setupBarChart();
                        // Re-setup slider only if the underlying data set for the slider labels needs to change significantly.
                        // For just filtering, this might not be necessary if rawTimeStamps for labels remains the same.
                        // However, if getHabitScores completely changes the set of available timestamps, then yes.
                        // For simplicity now, we assume the slider's 0..N range still maps to the filtered set.
                    } else {
                        Log.w(TAG, "Slider change: No scores found for the new range. Displaying no data.");
                        displayNoDataMessage();
                    }
                } else {
                    Log.w(TAG, "Slider change resulted in invalid indices: Start=" + startIndex + ", End=" + endIndex + " for rawTimeStamps size " + rawTimeStamps.size());
                }
            });
            Log.d(TAG, "setupChartSlider: Slider setup complete.");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up ChartSlider", e);
            if (chartSlider != null) chartSlider.setEnabled(false);
        }
    }

    private String dateFormatter(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            Log.w(TAG, "dateFormatter: Received null or empty timestamp.");
            return "N/A";
        }
        try {
            // Input format from database: "yyyy-MM-dd HH:mm:ss"
            SimpleDateFormat inputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inputSdf.parse(timestamp);

            // Output format for chart labels: "MM/dd"
            SimpleDateFormat outputSdf = new SimpleDateFormat("MM/dd", Locale.getDefault());
            if (date != null) {
                return outputSdf.format(date);
            } else {
                Log.w(TAG, "dateFormatter: Parsed date is null for timestamp: " + timestamp);
                return "Error"; // Or some other indicator
            }
        } catch (ParseException e) {
            Log.e(TAG, "dateFormatter: Error parsing date: " + timestamp, e);
            // Fallback to returning a portion of the timestamp if parsing fails
            if (timestamp.length() >= 5) { // "MM-dd" or "MM/dd"
                return timestamp.substring(5, 7) + "/" + timestamp.substring(8,10); // Attempt MM/dd
            }
        }
        return timestamp; // Fallback to original if all else fails
    }

    private void setupBottomNavigation() {
        if (bottomNavigationViewViz != null) {
            Log.d(TAG, "setupBottomNavigation: bottomNavigationViewViz FOUND.");
            // VizActivity is usually a detail screen, so no item might be pre-selected in bottom nav,
            // or you might select an item if it represents "viewing data" generally.
            // E.g. if you had R.id.navigation_visualize, you'd do:
            // bottomNavigationViewViz.setSelectedItemId(R.id.navigation_visualize);
            // For now, let's assume no specific item needs to be active by default for Viz.

            bottomNavigationViewViz.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;
                boolean finishCurrentActivity = false;
                boolean finishAffinityOnHome = false;

                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav (Viz): Home clicked");
                    intent = new Intent(VizActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    finishAffinityOnHome = true; // Clear task stack for Home
                    // finishCurrentActivity = true; // Not needed with finishAffinity
                } else if (itemId == R.id.navigation_record_data) {
                    Log.d(TAG, "BottomNav (Viz): Record Data clicked");
                    intent = new Intent(VizActivity.this, AddDataActivity.class);
                    if (selectedHabitId != -1L) { // Pass current habit ID back
                        intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
                    }
                    // Use CLEAR_TOP and SINGLE_TOP to bring existing instance to front or create new
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    finishCurrentActivity = true; // Finish Viz when going to record data
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav (Viz): Add Habit clicked");
                    intent = new Intent(VizActivity.this, AddHabitActivity.class);
                    // Standard navigation, decide if VizActivity should finish.
                    // If user might come back, don't finish. If it's a one-way trip, finish.
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // Or CLEAR_TOP | SINGLE_TOP
                    // finishCurrentActivity = true;
                }
                // Add other R.id.navigation_... cases if your menu has more items

                if (intent != null) {
                    try {
                        startActivity(intent);
                        if (finishAffinityOnHome) {
                            finishAffinity();
                        } else if (finishCurrentActivity) {
                            finish();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start activity from BottomNav (Viz) for itemId: " + item.getTitle(), e);
                        Toast.makeText(VizActivity.this, "Error opening " + item.getTitle(), Toast.LENGTH_SHORT).show();
                    }
                    return true; // Event consumed
                }
                return false; // Event not consumed
            });
        } else {
            Log.e(TAG, "setupBottomNavigation: bottomNavigationViewViz is NULL. Check layout ID 'bottom_navigation_viz'.");
        }
    }
}
