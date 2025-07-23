package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditDataActivity extends AppCompatActivity implements EditScoreAdapter.OnScoreInteractionListener {

    private static final String TAG = "EditDataActivity_DEBUG";
    public static final int UPDATE_SCORE_REQUEST_CODE = 101;
    // Key for receiving preselected habit ID from other activities (like AddDataActivity)
    public static final String EXTRA_PRESELECTED_HABIT_ID_FROM_ADD_DATA = "com.example.happyhabits.PRESELECTED_HABIT_ID_FROM_ADD_DATA";
    private static final String DEFAULT_HABIT_NAME_TO_SELECT = "Happy Life Tracker";


    private Toolbar toolbar;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomAppBar bottomAppBar;
    private BottomNavigationView bottomNavViewInBar;
    private FloatingActionButton fabHome;

    private Spinner spinnerEditHabitSelect;
    private RecyclerView recyclerViewEditScores;
    private EditScoreAdapter editScoreAdapter;

    private List<Habit> habitList = new ArrayList<>();
    private List<HabitScore> currentScoresList = new ArrayList<>();
    private HabitDbHelper dbHelper;
    private Habit selectedHabit;

    private long preselectedHabitIdFromIntent = -1L; // To store the ID passed via Intent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_data);

        // Retrieve preselected habit ID from Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_PRESELECTED_HABIT_ID_FROM_ADD_DATA)) {
            preselectedHabitIdFromIntent = intent.getLongExtra(EXTRA_PRESELECTED_HABIT_ID_FROM_ADD_DATA, -1L);
        }

        dbHelper = new HabitDbHelper(this);

        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        bottomAppBar = findViewById(R.id.bottom_app_bar);
        bottomNavViewInBar = findViewById(R.id.bottom_navigation_view_in_bar);
        fabHome = findViewById(R.id.fab_home);

        spinnerEditHabitSelect = findViewById(R.id.spinnerEditHabitSelect);
        recyclerViewEditScores = findViewById(R.id.recyclerViewEditScores);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Score Data");
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        if (toolbar != null && drawerLayout != null) {
            if (toggle.getDrawerArrowDrawable() != null) {
                toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            }
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }


        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent navigationIntent = null;
                if (itemId == R.id.nav_home) {
                    navigationIntent = new Intent(getApplicationContext(), HomeActivity.class);
                } else if (itemId == R.id.nav_add_habit) {
                    navigationIntent = new Intent(getApplicationContext(), AddHabitActivity.class);
                } else if (itemId == R.id.nav_add_score) {
                    navigationIntent = new Intent(getApplicationContext(), AddDataActivity.class);
                } else if (itemId == R.id.nav_edit_data) {
                    // Already on this screen
                } else if (itemId == R.id.nav_tutorial) {
                    navigationIntent = new Intent(getApplicationContext(), TrainingActivity1.class);
                } else if (itemId == R.id.nav_halo_chat) {
                    navigationIntent = new Intent(getApplicationContext(), AIConvActivity.class);
                } else if (itemId == R.id.nav_reminders_pi) {
                    navigationIntent = new Intent(getApplicationContext(), RemindandPIActivity.class);
                }

                if (navigationIntent != null) {
                    try {
                        startActivity(navigationIntent);
                    } catch (Exception e) {
                        Toast.makeText(EditDataActivity.this, "Error opening " + item.getTitle(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error starting activity: " + item.getTitle(), e);
                    }
                }
                if (drawerLayout != null) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
                return true;
            });
        }

        if (fabHome != null) {
            fabHome.setOnClickListener(v -> {
                try {
                    Intent homeIntent = new Intent(EditDataActivity.this, HomeActivity.class);
                    homeIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(homeIntent);
                } catch (Exception e) {
                    Toast.makeText(EditDataActivity.this, "Error opening Home.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error opening Home via FAB", e);
                }
            });
        }

        if (bottomNavViewInBar != null) {
            bottomNavViewInBar.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent bottomNavIntent = null;
                if (itemId == R.id.navigation_home) {
                    bottomNavIntent = new Intent(this, HomeActivity.class);
                } else if (itemId == R.id.navigation_add_habit) {
                    bottomNavIntent = new Intent(this, AddHabitActivity.class);
                } else if (itemId == R.id.navigation_record_data) {
                    bottomNavIntent = new Intent(this, AddDataActivity.class);
                }

                if (bottomNavIntent != null) {
                    bottomNavIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(bottomNavIntent);
                    return true;
                }
                return false;
            });
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        recyclerViewEditScores.setLayoutManager(new LinearLayoutManager(this));
        editScoreAdapter = new EditScoreAdapter(this, currentScoresList, this);
        recyclerViewEditScores.setAdapter(editScoreAdapter);

        new LoadHabitsForSpinnerTask(this).execute();

        spinnerEditHabitSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Check if the selected item is the hint (the first item at position 0)
                boolean isHintSelected = (position == 0 && parent.getAdapter().getItem(0) instanceof String &&
                        "Select a Habit to View Scores".equals(parent.getItemAtPosition(0).toString()));

                if (isHintSelected) {
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) {
                        editScoreAdapter.setScores(new ArrayList<>()); // Update adapter with empty list
                    }
                } else if (!habitList.isEmpty()) {
                    // Adjust index because the adapter has a hint at position 0
                    int actualHabitIndex = position - 1;

                    if (actualHabitIndex >= 0 && actualHabitIndex < habitList.size()) {
                        selectedHabit = habitList.get(actualHabitIndex);
                        loadScoresForHabit(String.valueOf(selectedHabit.getId()));
                    } else {
                        // This case should ideally not be reached if adapter and habitList are in sync
                        Log.w(TAG, "Spinner selection out of bounds for habitList. Position: " + position);
                        selectedHabit = null;
                        currentScoresList.clear();
                        if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                    }
                } else {
                    // habitList is empty, but somehow onItemSelected was called for a non-hint position
                    Log.w(TAG, "onItemSelected called with empty habitList for non-hint position: " + position);
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedHabit = null;
                currentScoresList.clear();
                if (editScoreAdapter != null) {
                    editScoreAdapter.setScores(new ArrayList<>());
                }
            }
        });
    }

    private static class LoadHabitsForSpinnerTask extends AsyncTask<Void, Void, List<Habit>> {
        private final WeakReference<EditDataActivity> activityReference;

        LoadHabitsForSpinnerTask(EditDataActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.d(TAG, "LoadHabitsTask: Activity is null, finishing, or dbHelper is null.");
                return new ArrayList<>();
            }
            try {
                return activity.dbHelper.getAllHabits();
            } catch (Exception e) {
                Log.e(TAG, "Error loading habits from database", e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> loadedHabits) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.d(TAG, "LoadHabitsTask onPostExecute: Activity is null or finishing.");
                return;
            }

            activity.habitList.clear();
            if (loadedHabits != null && !loadedHabits.isEmpty()) {
                activity.habitList.addAll(loadedHabits);
            }

            ArrayList<String> habitNamesForSpinner = new ArrayList<>();
            habitNamesForSpinner.add("Select a Habit to View Scores"); // Hint at position 0
            for (Habit habit : activity.habitList) {
                habitNamesForSpinner.add(habit.getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(activity,
                    android.R.layout.simple_spinner_item, habitNamesForSpinner);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            activity.spinnerEditHabitSelect.setAdapter(adapter);

            if (activity.habitList.isEmpty()) {
                Toast.makeText(activity, "No habits created yet. Please add a habit first.", Toast.LENGTH_LONG).show();
                activity.currentScoresList.clear();
                if (activity.editScoreAdapter != null) {
                    activity.editScoreAdapter.setScores(new ArrayList<>());
                }
                activity.selectedHabit = null; // Ensure selectedHabit is null
            } else {
                int selectionPositionInAdapter = 0; // Default to the hint "Select a Habit..."

                // 1. Try to select based on preselectedHabitIdFromIntent
                if (activity.preselectedHabitIdFromIntent != -1L) {
                    for (int i = 0; i < activity.habitList.size(); i++) {
                        if (activity.habitList.get(i).getId() == activity.preselectedHabitIdFromIntent) {
                            selectionPositionInAdapter = i + 1; // +1 for the hint in adapter
                            break;
                        }
                    }
                }

                // 2. If not found by ID, try to default to "Happy Life Tracker" or the first habit
                if (selectionPositionInAdapter == 0 && !activity.habitList.isEmpty()) { // Still on hint, but habits exist
                    boolean foundDefault = false;
                    // Try to find "Happy Life Tracker"
                    for (int i = 0; i < activity.habitList.size(); i++) {
                        if (DEFAULT_HABIT_NAME_TO_SELECT.equalsIgnoreCase(activity.habitList.get(i).getName())) {
                            selectionPositionInAdapter = i + 1; // +1 for the hint
                            foundDefault = true;
                            break;
                        }
                    }
                    // If "Happy Life Tracker" not found, default to the very first actual habit
                    if (!foundDefault) {
                        selectionPositionInAdapter = 1; // First actual habit is at index 1 in adapter
                    }
                }

                // Apply the determined selection
                // The 'false' argument prevents onItemSelected from being called for this programmatic selection
                activity.spinnerEditHabitSelect.setSelection(selectionPositionInAdapter, false);

                // Manually update selectedHabit and load scores if a habit (not the hint) was selected
                if (selectionPositionInAdapter > 0) { // An actual habit is selected
                    int actualHabitIndexInList = selectionPositionInAdapter - 1; // Adjust for hint
                    if (actualHabitIndexInList < activity.habitList.size()) {
                        activity.selectedHabit = activity.habitList.get(actualHabitIndexInList);
                        activity.loadScoresForHabit(String.valueOf(activity.selectedHabit.getId()));
                    } else {
                        // Should not happen if logic is correct
                        Log.w(TAG, "Calculated selection position is out of bounds for habitList.");
                        activity.selectedHabit = null;
                        activity.currentScoresList.clear();
                        if (activity.editScoreAdapter != null) activity.editScoreAdapter.setScores(new ArrayList<>());
                    }
                } else { // Hint is selected
                    activity.selectedHabit = null;
                    activity.currentScoresList.clear();
                    if (activity.editScoreAdapter != null) {
                        activity.editScoreAdapter.setScores(new ArrayList<>());
                    }
                }
            }
        }
    }

    private void loadScoresForHabit(String habitIdString) {
        if (habitIdString == null || habitIdString.trim().isEmpty()) {
            Log.d(TAG, "loadScoresForHabit: habitIdString is null or empty.");
            this.currentScoresList.clear();
            if (this.editScoreAdapter != null) {
                this.editScoreAdapter.setScores(new ArrayList<>());
            }
            return;
        }
        Log.d(TAG, "Loading scores for habit ID: " + habitIdString);
        new LoadScoresTask(this, habitIdString).execute();
    }

    private static class LoadScoresTask extends AsyncTask<Void, Void, List<HabitScore>> {
        private final WeakReference<EditDataActivity> activityReference;
        private final String habitIdToLoadString;

        LoadScoresTask(EditDataActivity context, String habitIdStr) {
            activityReference = new WeakReference<>(context);
            this.habitIdToLoadString = habitIdStr;
        }

        @Override
        protected List<HabitScore> doInBackground(Void... voids) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.d(TAG, "LoadScoresTask: Activity is null, finishing, or dbHelper is null.");
                return new ArrayList<>();
            }

            if (habitIdToLoadString == null || habitIdToLoadString.trim().isEmpty()) {
                Log.d(TAG, "LoadScoresTask: habitIdToLoadString is null or empty.");
                return new ArrayList<>();
            }

            try {
                int numericHabitId = Integer.parseInt(habitIdToLoadString.trim());
                if (numericHabitId <= 0) {
                    Log.w(TAG, "LoadScoresTask: Invalid numericHabitId: " + numericHabitId);
                    return new ArrayList<>();
                }
                return activity.dbHelper.getScoresForHabit(numericHabitId);
            } catch (NumberFormatException e) {
                Log.e(TAG, "LoadScoresTask: NumberFormatException for habitId: " + habitIdToLoadString, e);
                return new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "LoadScoresTask: Error loading scores from database for habitId: " + habitIdToLoadString, e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<HabitScore> scores) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.d(TAG, "LoadScoresTask onPostExecute: Activity is null or finishing.");
                return;
            }

            activity.currentScoresList.clear();
            if (scores != null && !scores.isEmpty()) {
                activity.currentScoresList.addAll(scores);
                Log.d(TAG, "Scores loaded for habit ID " + habitIdToLoadString + ": " + scores.size() + " items.");
            } else {
                Log.d(TAG, "No scores found or loaded for habit ID " + habitIdToLoadString);
                if (activity.selectedHabit != null && String.valueOf(activity.selectedHabit.getId()).equals(habitIdToLoadString)) {
                    Toast.makeText(activity, "No scores recorded for '" + activity.selectedHabit.getName() + "' yet.", Toast.LENGTH_SHORT).show();
                }
            }
            if (activity.editScoreAdapter != null) {
                activity.editScoreAdapter.setScores(new ArrayList<>(activity.currentScoresList)); // Pass a new list copy
            }
        }
    }

    @Override
    public void onEditScoreClicked(HabitScore habitScore, int position) {
        Intent intent = new Intent(this, UpdateScoreActivity.class);
        intent.putExtra(UpdateScoreActivity.EXTRA_SCORE_ID, habitScore.getScoreId());
        // It's good practice to ensure EXTRA_HABIT_ID_FK is not null before using it as a key
        // However, the original code had a check for the variable itself being null, which is unusual for a static final String.
        // Assuming the intent is to always pass this if available.
        intent.putExtra(UpdateScoreActivity.EXTRA_HABIT_ID_FK, habitScore.getHabitIdFk());
        startActivityForResult(intent, UPDATE_SCORE_REQUEST_CODE);
    }

    @Override
    public void onDeleteScoreClicked(HabitScore habitScore, int position) {
        String scoreTimestamp = habitScore.getTimestamp();
        String formattedDate = scoreTimestamp; // Default to raw timestamp if parsing fails
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
        try {
            Date date = inputFormat.parse(scoreTimestamp);
            if (date != null) {
                formattedDate = outputFormat.format(date);
            }
        } catch (ParseException e) {
            Log.w(TAG, "Error parsing timestamp for delete dialog: " + scoreTimestamp, e);
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Score")
                .setMessage("Are you sure you want to delete this score entry?\n\nHabit: " + habitScore.getHabitName() +
                        "\nScore: " + habitScore.getScore() +
                        "\nDate: " + formattedDate)
                .setPositiveButton(android.R.string.yes, (dialog, which) ->
                        new DeleteScoreTask(this, habitScore.getScoreId(), position).execute())
                .setNegativeButton(android.R.string.no, null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private static class DeleteScoreTask extends AsyncTask<Void, Void, Boolean> {
        private final WeakReference<EditDataActivity> activityReference;
        private final int scoreIdToDelete;
        private final int positionInAdapter;

        DeleteScoreTask(EditDataActivity context, int scoreId, int adapterPosition) {
            activityReference = new WeakReference<>(context);
            this.scoreIdToDelete = scoreId;
            this.positionInAdapter = adapterPosition;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) return false;
            return activity.dbHelper.deleteScore(scoreIdToDelete);
        }

        @Override
        protected void onPostExecute(Boolean success) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) return;

            if (success) {
                Toast.makeText(activity, "Score deleted", Toast.LENGTH_SHORT).show();
                // Try to remove from adapter directly for smoother UI
                boolean removedFromAdapter = false;
                if (activity.editScoreAdapter != null && activity.currentScoresList != null &&
                        positionInAdapter >= 0 && positionInAdapter < activity.currentScoresList.size() &&
                        activity.currentScoresList.get(positionInAdapter).getScoreId() == scoreIdToDelete) {
                    try {
                        activity.currentScoresList.remove(positionInAdapter);
                        activity.editScoreAdapter.notifyItemRemoved(positionInAdapter);
                        // Optional: If you use range notifications for subsequent items
                        // activity.editScoreAdapter.notifyItemRangeChanged(positionInAdapter, activity.currentScoresList.size());
                        removedFromAdapter = true;
                    } catch (IndexOutOfBoundsException e) {
                        Log.e(TAG, "Error removing item from adapter after delete", e);
                        // Fallback to full reload if direct removal fails
                        removedFromAdapter = false;
                    }
                }

                if (!removedFromAdapter) {
                    // Fallback: Reload scores for the currently selected habit
                    if (activity.selectedHabit != null) {
                        Log.d(TAG, "DeleteScoreTask: Fallback - reloading scores for " + activity.selectedHabit.getName());
                        activity.loadScoresForHabit(String.valueOf(activity.selectedHabit.getId()));
                    } else {
                        // If no habit is selected (e.g., if delete somehow cleared it), clear list
                        Log.d(TAG, "DeleteScoreTask: Fallback - no selected habit, clearing scores list.");
                        activity.currentScoresList.clear();
                        if(activity.editScoreAdapter != null) activity.editScoreAdapter.setScores(new ArrayList<>());
                    }
                }
            } else {
                Toast.makeText(activity, "Failed to delete score", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == UPDATE_SCORE_REQUEST_CODE && resultCode == RESULT_OK) {
            Toast.makeText(this, "Score updated successfully.", Toast.LENGTH_SHORT).show();
            if (selectedHabit != null) {
                // Reload scores for the currently selected habit to reflect changes
                loadScoresForHabit(String.valueOf(selectedHabit.getId()));
            } else {
                // If no habit was selected (should be rare here), reload the habit list
                // to ensure spinner is up-to-date and potentially re-trigger selection logic.
                new LoadHabitsForSpinnerTask(this).execute();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            // dbHelper.close(); // Consider if dbHelper should be closed here or managed by its lifecycle
        }
        super.onDestroy();
    }
}
