package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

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
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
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
    public static final String EXTRA_SELECTED_HABIT_NAME = "SELECTED_HABIT_NAME";
    public static final String EXTRA_SELECTED_HABIT_ID = "SELECTED_HABIT_ID";

    private long preselectedHabitId = -1L;

    private Toolbar toolbar;
    private String selectedHabitName = "Selected Habit";
    private long selectedHabitId = -1L;

    private BarChart barChart;
    private LineChart lineChart;
    private RangeSlider chartSlider;
    private HabitDbHelper habitDbHelper;
    private Switch graphLayoutSwitch;
    private ArrayList<HabitScore> habitScores;
    private String startTimeStamp;
    private String endTimeStamp;
    private TextView textViewNoData;

    private DrawerLayout drawerLayoutViz;
    private NavigationView navigationViewViz;
    private BottomAppBar bottomAppBarViz;
    private BottomNavigationView bottomNavViewInBarViz;
    private FloatingActionButton fabHomeViz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viz);

        toolbar = findViewById(R.id.toolbar_viz);
        setSupportActionBar(toolbar);

        drawerLayoutViz = findViewById(R.id.drawer_layout_viz);
        navigationViewViz = findViewById(R.id.nav_view_viz);
        bottomAppBarViz = findViewById(R.id.bottom_app_bar_viz);
        bottomNavViewInBarViz = findViewById(R.id.bottom_navigation_view_in_bar_viz);
        fabHomeViz = findViewById(R.id.fab_home_viz);

        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        chartSlider = findViewById(R.id.chartSlider);
        graphLayoutSwitch = findViewById(R.id.graphLayoutSwitch);
        textViewNoData = findViewById(R.id.textViewNoData);

        if (textViewNoData != null) {
            textViewNoData.setVisibility(View.GONE);
        }

        habitDbHelper = new HabitDbHelper(this);
        habitScores = new ArrayList<>();

        Intent intentExtras = getIntent();
        if (intentExtras != null) {
            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_NAME)) {
                selectedHabitName = intentExtras.getStringExtra(EXTRA_SELECTED_HABIT_NAME);
            }
            if (intentExtras.hasExtra(EXTRA_SELECTED_HABIT_ID)) {
                selectedHabitId = intentExtras.getLongExtra(EXTRA_SELECTED_HABIT_ID, -1L);
                preselectedHabitId = selectedHabitId;
            } else {
                Toast.makeText(this, "Habit ID not provided.", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Error: Could not load habit data.", Toast.LENGTH_LONG).show();
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false); // Burger icon will handle drawer
            if (selectedHabitName != null && !selectedHabitName.equals("Selected Habit") && !selectedHabitName.isEmpty()) {
                getSupportActionBar().setTitle(selectedHabitName + " Data");
            } else if (selectedHabitId != -1L) {
                getSupportActionBar().setTitle("Data for Habit ID: " + selectedHabitId);
            } else {
                getSupportActionBar().setTitle("Visualizations"); // Default title for toolbar
            }
        }

        setupNavigationDrawer();
        setupBottomAppBarAndFab();

        if (selectedHabitId != -1L) {
            getHabitScores();
            if (habitScores != null && !habitScores.isEmpty()) {
                if (textViewNoData != null) textViewNoData.setVisibility(View.GONE);
                setupLineChart();
                setupBarChart();
                setupChartSlider();
            } else {
                displayNoDataMessage();
            }
        } else {
            displayNoDataMessage();
        }
        setupGraphSwitch();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutViz != null && drawerLayoutViz.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutViz.closeDrawer(GravityCompat.START);
                } else {
                    // Navigate back to AddDataActivity, similar to Up button
                    Intent addDataIntent = new Intent(VizActivity.this, AddDataActivity.class);
                    if (selectedHabitId != -1L) {
                        addDataIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
                    }
                    addDataIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(addDataIntent);
                    finish();
                }
            }
        });
    }

    private void setupNavigationDrawer() {
        if (toolbar != null && drawerLayoutViz != null && navigationViewViz != null) {
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayoutViz, toolbar, R.string.nav_open, R.string.nav_close);
            toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            drawerLayoutViz.addDrawerListener(toggle);
            toggle.syncState();

            navigationViewViz.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.nav_home) { // Assuming your menu item for home is nav_home_page
                    intent = new Intent(VizActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finishAffinity();
                } else if (itemId == R.id.nav_tutorial) {
                    intent = new Intent(getApplicationContext(), TrainingActivity1.class);
                } else if (itemId == R.id.nav_halo_chat) {
                    intent = new Intent(getApplicationContext(), AIConvActivity.class);
                } else if (itemId == R.id.nav_add_score) {
                    intent = new Intent(getApplicationContext(), AddDataActivity.class);
                } else if (itemId == R.id.nav_add_habit) {
                    intent = new Intent(getApplicationContext(), AddHabitActivity.class);
                } else if (itemId == R.id.nav_reminders_pi) {
                    intent = new Intent(getApplicationContext(), RemindandPIActivity.class);
                } else if (itemId == R.id.nav_edit_data) {
                    intent = new Intent(getApplicationContext(), EditDataActivity.class);
                }


                if (intent != null && itemId != R.id.nav_home) { // Home already handled with finishAffinity
                    if (itemId == R.id.nav_add_score && selectedHabitId != -1L) {
                        intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish(); // Finish Viz when going to AddData to avoid stack buildup
                    } else {
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(intent);
                    }
                }

                drawerLayoutViz.closeDrawer(GravityCompat.START);
                return true;
            });
        }
    }

// Inside VizActivity.java

    private void setupBottomAppBarAndFab() {
        if (fabHomeViz != null) {
            fabHomeViz.setOnClickListener(v -> {
                Intent intent = new Intent(VizActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finishAffinity();
            });
        }

        if (bottomNavViewInBarViz != null) {
            bottomNavViewInBarViz.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.navigation_record_data) {
                    intent = new Intent(VizActivity.this, AddDataActivity.class);
                    if (selectedHabitId != -1L) {
                        intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, selectedHabitId);
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish(); // Finish VizActivity when going to AddDataActivity
                    return true; // Consume the event
                } else if (itemId == R.id.navigation_add_habit) {
                    intent = new Intent(VizActivity.this, AddHabitActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    // Decide if you want to finish VizActivity here
                    return true; // Consume the event
                } else if (itemId == R.id.navigation_home) {
                    // Simplified: We are in VizActivity, so we are definitely not HomeActivity.
                    // Always navigate to HomeActivity.
                    intent = new Intent(VizActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finishAffinity(); // Clear the task and finish this activity
                    return true; // Consume the event
                }
                return false;
            });
        }
    }



    private void displayNoDataMessage() {
        if (textViewNoData != null) {
            textViewNoData.setText("No chart data available for " + (selectedHabitName.equals("Selected Habit") ? "the selected habit" : "'" + selectedHabitName + "'"));
            textViewNoData.setVisibility(View.VISIBLE);
        }
        if (barChart != null) barChart.clear();
        if (lineChart != null) lineChart.clear();
        if (chartSlider != null) {
            chartSlider.setEnabled(false);
        }
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayoutViz != null && drawerLayoutViz.isDrawerOpen(GravityCompat.START)) {
                drawerLayoutViz.closeDrawer(GravityCompat.START);
            } else if (drawerLayoutViz != null) {
                drawerLayoutViz.openDrawer(GravityCompat.START);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void getHabitScores() {
        if (habitDbHelper == null || preselectedHabitId == -1L) {
            habitScores = new ArrayList<>();
            return;
        }

        int habitIdAsInt;
        if (preselectedHabitId > Integer.MAX_VALUE || preselectedHabitId < Integer.MIN_VALUE) {
            Toast.makeText(this, "Error: Habit ID is too large.", Toast.LENGTH_LONG).show();
            habitScores = new ArrayList<>();
        } else {
            habitIdAsInt = (int) preselectedHabitId;
            try {
                habitScores = habitDbHelper.getHabitScoresByHabitIdAndTimeRange(habitIdAsInt, startTimeStamp, endTimeStamp);
            } catch (Exception e) {
                habitScores = new ArrayList<>();
            }

            if (habitScores == null) {
                habitScores = new ArrayList<>();
            } else if (!habitScores.isEmpty()) {
                try {
                    Collections.sort(habitScores, Comparator.comparing(HabitScore::getTimestamp));
                } catch (NullPointerException e) {
                    Log.e(TAG, "NPE during sorting scores", e);
                }
            }
        }
    }


    private void setupBarChart() {
        if (barChart == null) return;
        if (habitScores == null || habitScores.isEmpty()) {
            barChart.clear();
            barChart.invalidate();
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
                barChart.clear();
                barChart.invalidate();
                return;
            }

            BarDataSet dataSet = new BarDataSet(entries, selectedHabitName + " Scores");
            dataSet.setValueTextSize(10f);
            BarData barData = new BarData(dataSet);
            barData.setBarWidth(0.9f);

            XAxis xAxis = barChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(Math.min(timeStampsFormatted.size(), 7), false);
            xAxis.setDrawGridLines(false);

            barChart.setData(barData);
            barChart.setFitBars(true);
            barChart.getDescription().setEnabled(false);
            barChart.getLegend().setEnabled(true);
            barChart.animateY(1000);
            barChart.setDrawValueAboveBar(true);
            barChart.setTouchEnabled(true);
            barChart.setDragEnabled(true);
            barChart.setScaleEnabled(true);
            barChart.setPinchZoom(true);
            barChart.invalidate();
        } catch (Exception e) {
            barChart.clear();
            barChart.invalidate();
        }
    }

    private void setupLineChart() {
        if (lineChart == null) return;
        if (habitScores == null || habitScores.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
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
                lineChart.clear();
                lineChart.invalidate();
                return;
            }

            LineDataSet dataSet = new LineDataSet(entries, selectedHabitName + " Scores");
            dataSet.setLineWidth(2f);
            dataSet.setCircleRadius(4f);
            dataSet.setDrawCircleHole(false);
            dataSet.setValueTextSize(10f);

            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            XAxis xAxis = lineChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(timeStampsFormatted));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(Math.min(timeStampsFormatted.size(), 7), false);
            xAxis.setDrawGridLines(false);

            lineChart.getDescription().setEnabled(false);
            lineChart.getLegend().setEnabled(true);
            lineChart.animateX(1000);
            lineChart.setTouchEnabled(true);
            lineChart.setDragEnabled(true);
            lineChart.setScaleEnabled(true);
            lineChart.setPinchZoom(true);
            lineChart.invalidate();
        } catch (Exception e) {
            lineChart.clear();
            lineChart.invalidate();
        }
    }

    private void setupGraphSwitch() {
        if (graphLayoutSwitch == null) return;
        graphLayoutSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (barChart != null) barChart.setVisibility(View.VISIBLE);
                if (lineChart != null) lineChart.setVisibility(View.GONE);
            } else {
                if (barChart != null) barChart.setVisibility(View.GONE);
                if (lineChart != null) lineChart.setVisibility(View.VISIBLE);
            }
        });
        graphLayoutSwitch.setChecked(false);
        if (lineChart != null) lineChart.setVisibility(View.VISIBLE); // Default to line chart
        if (barChart != null) barChart.setVisibility(View.GONE);
    }


    private void setupChartSlider() {
        if (chartSlider == null) return;
        if (habitScores == null || habitScores.isEmpty()) {
            chartSlider.setEnabled(false);
            chartSlider.setValues(0f, 0f);
            return;
        }

        chartSlider.setEnabled(true);

        try {
            final ArrayList<String> rawTimeStamps = new ArrayList<>();
            final ArrayList<String> formattedTimeStampsForSliderLabel = new ArrayList<>();

            for (HabitScore score : habitScores) {
                if (score != null && score.getTimestamp() != null) {
                    rawTimeStamps.add(score.getTimestamp());
                    formattedTimeStampsForSliderLabel.add(dateFormatter(score.getTimestamp()));
                }
            }

            if (rawTimeStamps.isEmpty()) {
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

            if (!rawTimeStamps.isEmpty()) {
                if (startTimeStamp == null) {
                    startTimeStamp = rawTimeStamps.get(0);
                }
                if (endTimeStamp == null) {
                    endTimeStamp = rawTimeStamps.get(rawTimeStamps.size() -1);
                }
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

                    startTimeStamp = rawTimeStamps.get(startIndex);
                    endTimeStamp = rawTimeStamps.get(endIndex);
                    getHabitScores();

                    if (habitScores != null && !habitScores.isEmpty()) {
                        if (textViewNoData != null) textViewNoData.setVisibility(View.GONE);
                        setupLineChart();
                        setupBarChart();
                    } else {
                        displayNoDataMessage();
                    }
                }
            });
        } catch (Exception e) {
            if (chartSlider != null) chartSlider.setEnabled(false);
        }
    }

    private String dateFormatter(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return "N/A";
        }
        try {
            SimpleDateFormat inputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inputSdf.parse(timestamp);
            SimpleDateFormat outputSdf = new SimpleDateFormat("MM/dd", Locale.getDefault());
            if (date != null) {
                return outputSdf.format(date);
            } else {
                return "Error";
            }
        } catch (ParseException e) {
            if (timestamp.length() >= 10) { // yyyy-MM-dd
                return timestamp.substring(5, 7) + "/" + timestamp.substring(8,10); // MM/dd
            }
        }
        return timestamp;
    }

    @Override
    protected void onDestroy() {
        if (habitDbHelper != null) {
            habitDbHelper.close();
        }
        super.onDestroy();
    }
}

