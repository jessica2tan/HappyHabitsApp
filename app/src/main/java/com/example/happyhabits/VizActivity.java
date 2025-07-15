package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Switch;
// Toast can be removed if not used for debugging the ID, or kept for future use.
// import android.widget.Toast;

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
import com.google.android.material.slider.RangeSlider;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class VizActivity extends AppCompatActivity {

    private static final String TAG = "VizActivity";
    public static final String EXTRA_SELECTED_HABIT_NAME = "SELECTED_HABIT_NAME"; // Key for habit name
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";   // Key for habit ID
    private int preselectedHabitId = -1;

    private Toolbar toolbar;
    private String selectedHabitName = "Selected Habit"; // Default title
    private int selectedHabitId = -1; // Variable to store the received habit ID

    private BarChart barChart;

    private LineChart lineChart;

    private RangeSlider chartSlider;
    private HabitDbHelper habitDbHelper;

    private Switch graphLayoutSwitch;
    private ArrayList<HabitScore> habitScores;
    private String startTimeStamp;
    private String endTimeStamp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viz);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        chartSlider = findViewById(R.id.chartSlider);

        graphLayoutSwitch = findViewById(R.id.graphLayoutSwitch);

        toolbar = findViewById(R.id.toolbar_viz);
        setSupportActionBar(toolbar);
        habitDbHelper = new HabitDbHelper(this);
        getHabitScores();
        setupLineChart();
        setupBarChart();
        setupGraphSwitch();
        setupChartSlider();



        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_SELECTED_HABIT_NAME)) {
                selectedHabitName = intent.getStringExtra(EXTRA_SELECTED_HABIT_NAME);
            } else {
                Log.w(TAG, "No habit name passed to VizActivity. Using default title for name.");
                // Consider how to handle if name is missing - maybe finish() or show generic error
            }

            // RETRIEVE THE HABIT ID HERE
            if (intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
                selectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1); // -1 is a default if not found
                Log.d(TAG, "Received Habit ID: " + selectedHabitId);
                // You can add a Toast for quick verification during development:
                // Toast.makeText(this, "Habit ID: " + selectedHabitId, Toast.LENGTH_SHORT).show();
            } else {
                Log.w(TAG, "No habit ID passed to VizActivity. Visualization might not work correctly.");
                // Consider how to handle if ID is missing (e.g., finish activity, show error message)
                // selectedHabitId will remain -1 in this case.
            }
        } else {
            Log.e(TAG, "Intent was null when starting VizActivity. Cannot retrieve extras.");
            // This case is unlikely if started normally but good for robustness.
        }

        // Enable the Up button (back arrow)
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            // Set dynamic title using the retrieved habit name
            if (selectedHabitName != null && !selectedHabitName.equals("Selected Habit")) {
                actionBar.setTitle(selectedHabitName + " Data");
            } else {
                actionBar.setTitle("Habit Data"); // Fallback title
            }
        } else {
            Log.e(TAG, "ActionBar not found for VizActivity!");
        }

        Log.d(TAG, "VizActivity onCreate completed. Toolbar set. Habit Name: " + selectedHabitName + ", Habit ID: " + selectedHabitId);

        // Now you can use 'selectedHabitId' to fetch data for this specific habit
        // from your database or other data source to populate your visualization.
        // Example: loadDataForHabit(selectedHabitId);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.viz_toolbar_menu, menu); // Inflate your menu
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == android.R.id.home) {
            Log.d(TAG, "Up button (back arrow) clicked. Navigating to AddDataActivity.");
            Intent addDataIntent = new Intent(VizActivity.this, AddDataActivity.class);
            // If AddDataActivity needs the habit ID to be pre-selected when returning, pass it back.
            // This helps if the user was on a specific habit in AddDataActivity before coming here.
            if (selectedHabitId != -1) { // Only pass it if we successfully received it
                addDataIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
            }
            addDataIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(addDataIntent);
            finish();
            return true;
        } else if (itemId == R.id.action_home_viz) {
            Log.d(TAG, "Home icon clicked. Navigating to HomeActivity.");
            Intent homeIntent = new Intent(VizActivity.this, HomeActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void getHabitScores() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
            preselectedHabitId = intent.getIntExtra(EXTRA_SELECTED_HABIT_ID, -1);
        }

        habitScores = habitDbHelper.getHabitScoresByHabitIdAndTimeRange(preselectedHabitId, startTimeStamp, endTimeStamp);
    }

    private void setupBarChart() {
        try {
            ArrayList<String> timeStamps = new ArrayList<>();
            habitScores.forEach(habitScore -> {
                timeStamps.add(dateFormatter(habitScore.getTimestamp()));
            });
            ArrayList<BarEntry> entries = new ArrayList<>();

            for (int i = 0; i < habitScores.size(); i++) {
                entries.add(new BarEntry(i, habitScores.get(i).getScore()));
            }

            BarDataSet dataSet = new BarDataSet(entries, "Habit Scores");
            BarData barData = new BarData(dataSet);
            barData.setBarWidth(0.9f);

            XAxis xAxis = barChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStamps));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(timeStamps.size());
            xAxis.setDrawGridLines(false);

            barChart.setData(barData);
            barChart.setFitBars(true); // make the x-axis fit exactly all bars
            barChart.getDescription().setEnabled(false);
            barChart.animateY(1000);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void setupLineChart() {
        try {
            ArrayList<String> timeStamps = new ArrayList<>();
            habitScores.forEach(habitScore -> {
                timeStamps.add(dateFormatter(habitScore.getTimestamp()));
            });
            ArrayList<Entry> entries = new ArrayList<>();

            for (int i = 0; i < habitScores.size(); i++) {
                entries.add(new Entry(i, habitScores.get(i).getScore()));
            }

            LineDataSet dataSet = new LineDataSet(entries, "Habit Scores");
            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            XAxis xAxis = lineChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStamps));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(timeStamps.size());
            xAxis.setDrawGridLines(false);

            lineChart.getDescription().setEnabled(false);
            lineChart.animateY(1000);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void setupGraphSwitch() {
        graphLayoutSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                barChart.setVisibility(View.VISIBLE);
                lineChart.setVisibility(View.GONE);
            }else {
                barChart.setVisibility(View.GONE);
                lineChart.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupChartSlider() {
        try {
            chartSlider.setValueTo(habitScores.size());
            chartSlider.setValues(0f, (float) habitScores.size());
            ArrayList<String> timeStamps = new ArrayList<>();
            for (int i = 0; i < habitScores.size(); i++) {
                timeStamps.add(habitScores.get(i).getTimestamp());
            }

        chartSlider.setLabelFormatter(value -> {
            int index = Math.round(value);
            if (index >= 0 && index < timeStamps.size()) {
                return timeStamps.get(index);
            } else {
                return "";
            }
        });

        chartSlider.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> timeStampValues = slider.getValues();
            int timeStampStart = Math.round(timeStampValues.get(0));
            int timeStampEnd = Math.round(timeStampValues.get(1));

            String timeStampStartLabel = timeStamps.get(timeStampStart - 1);
            String timeStampEndLabel = timeStamps.get(timeStampEnd - 1);

            startTimeStamp = timeStampStartLabel;
            endTimeStamp = timeStampEndLabel;

            getHabitScores();
            setupLineChart();
            setupBarChart();
        });
        }
        catch (Exception e) {
            Log.e("Failed", e.toString());
        }
    }

    private String dateFormatter(String timestamp) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = sdf.parse(timestamp);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            int month = cal.get(Calendar.MONTH) + 1;
            int day = cal.get(Calendar.DAY_OF_MONTH);
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(month);
            stringBuilder.append('/');
            stringBuilder.append(day);
            String dateString = stringBuilder.toString();
            return dateString;

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }
}

    // Example placeholder for where you'd load data using the ID:
    // private void loadDataForHabit(int habitId) {
    //     if (habitId == -1) {
    //         Log.e(TAG, "Cannot load data: Habit ID is invalid.");
    //         // Show error to user or handle appropriately
    //         return;
    //     }
    //     Log.d(TAG, "Would now load data for habit ID: " + habitId);
    //     // ... your data loading logic here ...
    // }