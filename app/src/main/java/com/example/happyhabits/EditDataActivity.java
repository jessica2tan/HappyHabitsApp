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
import androidx.core.content.ContextCompat; // For getColor
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import com.google.android.material.bottomnavigation.BottomNavigationView;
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

    private Toolbar toolbarEditData;
    private DrawerLayout drawerLayoutEditData;
    private NavigationView navigationViewEditData;
    private BottomNavigationView bottomNavigationEditData;

    private Spinner spinnerEditHabitSelect;
    private RecyclerView recyclerViewEditScores;
    private EditScoreAdapter editScoreAdapter;

    private List<Habit> habitList = new ArrayList<>();
    private List<HabitScore> currentScoresList = new ArrayList<>();
    private HabitDbHelper dbHelper;
    private Habit selectedHabit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_data);
        Log.d(TAG, "onCreate: Activity started");

        dbHelper = new HabitDbHelper(this);

        toolbarEditData = findViewById(R.id.toolbar_edit_data);
        drawerLayoutEditData = findViewById(R.id.drawer_layout_edit_data);
        navigationViewEditData = findViewById(R.id.nav_view_edit_data);
        bottomNavigationEditData = findViewById(R.id.bottom_navigation_edit_data);
        spinnerEditHabitSelect = findViewById(R.id.spinnerEditHabitSelect);
        recyclerViewEditScores = findViewById(R.id.recyclerViewEditScores);

        setSupportActionBar(toolbarEditData);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Score Data");
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayoutEditData, toolbarEditData, R.string.nav_open, R.string.nav_close);
        if (toolbarEditData.getNavigationIcon() != null) {
            toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.white));
        }
        drawerLayoutEditData.addDrawerListener(toggle);
        toggle.syncState();

        navigationViewEditData.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent = null;
            if (itemId == R.id.nav_home) {
                intent = new Intent(getApplicationContext(), HomeActivity.class);
            } else if (itemId == R.id.nav_add_habit) {
                intent = new Intent(getApplicationContext(), AddHabitActivity.class);
            } else if (itemId == R.id.nav_add_score) {
                intent = new Intent(getApplicationContext(), AddDataActivity.class);
            } else if (itemId == R.id.nav_edit_data) {
                Log.d(TAG, "Navigation Drawer: Edit Data selected (already here).");
            } else if (itemId == R.id.nav_tutorial) {
                intent = new Intent(getApplicationContext(), TrainingActivity1.class);
            } else if (itemId == R.id.nav_halo_chat) {
                intent = new Intent(getApplicationContext(), AIConvActivity.class);
            } else if (itemId == R.id.nav_reminders_pi) {
                intent = new Intent(getApplicationContext(), RemindandPIActivity.class);
            }

            if (intent != null) {
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to start activity for itemId: " + item.getTitle(), e);
                    Toast.makeText(EditDataActivity.this, "Error opening " + item.getTitle(), Toast.LENGTH_SHORT).show();
                }
            }
            drawerLayoutEditData.closeDrawer(GravityCompat.START);
            return true;
        });

        setupBottomNavigation(bottomNavigationEditData);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutEditData.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutEditData.closeDrawer(GravityCompat.START);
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
                boolean isHintSelected = false;
                if (parent.getAdapter().getCount() > 0 && parent.getItemAtPosition(0) instanceof String) {
                    isHintSelected = (position == 0 && "Select a Habit to View Scores".equals(parent.getItemAtPosition(0).toString()));
                }

                if (isHintSelected) {
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                    Log.d(TAG, "Spinner: 'Select Habit' selected.");
                } else if (!habitList.isEmpty()) {
                    int actualHabitIndex = position -1; // Since "Select..." is at adapter index 0

                    if (actualHabitIndex >= 0 && actualHabitIndex < habitList.size()) {
                        selectedHabit = habitList.get(actualHabitIndex);
                        Log.d(TAG, "Spinner: Habit selected: " + selectedHabit.getName() + " with ID (obj): " + selectedHabit.getId());
                        loadScoresForHabit(String.valueOf(selectedHabit.getId()));
                    } else {
                        selectedHabit = null;
                        currentScoresList.clear();
                        if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                        Log.w(TAG, "Spinner: Invalid position or habit not found. Position: " + position + ", ActualIndex: " + actualHabitIndex);
                    }
                } else {
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                    Log.d(TAG, "Spinner: Habit list is empty, clearing scores.");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedHabit = null;
                currentScoresList.clear();
                if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                Log.d(TAG, "Spinner: Nothing selected.");
            }
        });
        Log.d(TAG, "onCreate: Setup complete.");
    }

    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent = null;
            if (itemId == R.id.navigation_home) {
                intent = new Intent(this, HomeActivity.class);
            } else if (itemId == R.id.navigation_add_habit) {
                intent = new Intent(this, AddHabitActivity.class);
            } else if (itemId == R.id.navigation_record_data) {
                intent = new Intent(this, AddDataActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }
            return false;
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
                return new ArrayList<>();
            }
            try {
                return activity.dbHelper.getAllHabits();
            } catch (Exception e) {
                Log.e(TAG, "LoadHabitsForSpinnerTask: Error fetching habits.", e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) return;

            activity.habitList.clear();
            if (habits != null && !habits.isEmpty()) {
                activity.habitList.addAll(habits);
            }

            ArrayList<String> habitNames = new ArrayList<>();
            habitNames.add("Select a Habit to View Scores"); // Hint
            for (Habit habit : activity.habitList) {
                habitNames.add(habit.getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(activity,
                    android.R.layout.simple_spinner_item, habitNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            activity.spinnerEditHabitSelect.setAdapter(adapter);

            if (activity.habitList.isEmpty()) {
                Toast.makeText(activity, "No habits created yet. Add a habit first.", Toast.LENGTH_LONG).show();
            }
            activity.currentScoresList.clear();
            if (activity.editScoreAdapter != null) {
                activity.editScoreAdapter.setScores(new ArrayList<>());
            }
        }
    }

    private void loadScoresForHabit(String habitIdString) {
        if (habitIdString == null || habitIdString.trim().isEmpty()) {
            Log.w(TAG, "loadScoresForHabit: habitIdString is null or empty. Clearing scores.");
            this.currentScoresList.clear();
            if (this.editScoreAdapter != null) {
                this.editScoreAdapter.setScores(new ArrayList<>());
            }
            return;
        }
        Log.d(TAG, "loadScoresForHabit: Loading scores for habit ID (String): " + habitIdString);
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
                Log.w(TAG, "LoadScoresTask: Aborting - activity/dbHelper null or activity finishing.");
                return new ArrayList<>();
            }

            if (habitIdToLoadString == null || habitIdToLoadString.trim().isEmpty()) {
                Log.w(TAG, "LoadScoresTask: Aborting - habitIdToLoadString is null or empty.");
                return new ArrayList<>();
            }

            try {
                int numericHabitId = Integer.parseInt(habitIdToLoadString.trim());
                if (numericHabitId <= 0) {
                    Log.w(TAG, "LoadScoresTask: Aborting - parsed numericHabitId is invalid: " + numericHabitId);
                    return new ArrayList<>();
                }
                Log.d(TAG, "LoadScoresTask: Fetching scores for numeric habit ID: " + numericHabitId);
                return activity.dbHelper.getScoresForHabit(numericHabitId);

            } catch (NumberFormatException e) {
                Log.e(TAG, "LoadScoresTask: Failed to parse habit ID string: '" + habitIdToLoadString + "'", e);
                return new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "LoadScoresTask: Error fetching scores for string habit ID " + habitIdToLoadString, e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<HabitScore> scores) {
            EditDataActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) return;

            activity.currentScoresList.clear();
            if (scores != null && !scores.isEmpty()) {
                activity.currentScoresList.addAll(scores);
                Log.d(TAG, "LoadScoresTask: Scores loaded for habit (original string ID: " + habitIdToLoadString + "). Count: " + scores.size());
            } else {
                Log.d(TAG, "LoadScoresTask: No scores found for habit (original string ID: " + habitIdToLoadString + ")");
                if (activity.selectedHabit != null && String.valueOf(activity.selectedHabit.getId()).equals(habitIdToLoadString)) {
                    Toast.makeText(activity, "No scores recorded for '" + activity.selectedHabit.getName() + "' yet.", Toast.LENGTH_SHORT).show();
                }
            }
            if (activity.editScoreAdapter != null) {
                activity.editScoreAdapter.setScores(new ArrayList<>(activity.currentScoresList));
            }
        }
    }

    @Override
    public void onEditScoreClicked(HabitScore habitScore, int position) {
        Log.d(TAG, "onEditScoreClicked: Score ID " + habitScore.getScoreId() + " for habit '" + habitScore.getHabitName() + "' at position " + position);
        Intent intent = new Intent(this, UpdateScoreActivity.class);
        intent.putExtra(UpdateScoreActivity.EXTRA_SCORE_ID, habitScore.getScoreId());
        // You can still pass EXTRA_HABIT_ID_FK if UpdateScoreActivity uses it,
        // or remove it if UpdateScoreActivity solely relies on the data fetched via EXTRA_SCORE_ID.
        // For robustness and clarity, if UpdateScoreActivity needs the habit ID FK early,
        // it's fine to pass it. The previous implementation of UpdateScoreActivity loads the HabitScore
        // which contains habitIdFk anyway.
        if (UpdateScoreActivity.EXTRA_HABIT_ID_FK != null) { // Defensive check
            intent.putExtra(UpdateScoreActivity.EXTRA_HABIT_ID_FK, habitScore.getHabitIdFk());
        }
        startActivityForResult(intent, UPDATE_SCORE_REQUEST_CODE);
    }

    @Override
    public void onDeleteScoreClicked(HabitScore habitScore, int position) {
        String scoreTimestamp = habitScore.getTimestamp();
        String formattedDate = scoreTimestamp;
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
        try {
            Date date = inputFormat.parse(scoreTimestamp);
            if (date != null) formattedDate = outputFormat.format(date);
        } catch (ParseException e) {
            Log.w(TAG, "Could not parse timestamp for delete dialog: " + scoreTimestamp, e);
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
                // Check if the item is still at the expected position before removing
                if (activity.editScoreAdapter != null && activity.currentScoresList != null &&
                        positionInAdapter >= 0 && positionInAdapter < activity.currentScoresList.size() &&
                        activity.currentScoresList.get(positionInAdapter).getScoreId() == scoreIdToDelete) {

                    activity.currentScoresList.remove(positionInAdapter);
                    activity.editScoreAdapter.notifyItemRemoved(positionInAdapter);
                    // Optional: if your adapter needs a range update for subsequent items after removal
                    // activity.editScoreAdapter.notifyItemRangeChanged(positionInAdapter, activity.currentScoresList.size());
                } else {
                    // If position is no longer valid or item changed, reload all scores for the habit
                    Log.w(TAG, "DeleteScoreTask: Position mismatch or list changed. Reloading scores for selected habit.");
                    if (activity.selectedHabit != null) {
                        activity.loadScoresForHabit(String.valueOf(activity.selectedHabit.getId()));
                    } else {
                        // If no habit is selected, clear the list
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
            Log.d(TAG, "onActivityResult: Received RESULT_OK from UpdateScoreActivity.");
            if (selectedHabit != null) {
                loadScoresForHabit(String.valueOf(selectedHabit.getId()));
            } else {
                Log.w(TAG, "onActivityResult: selectedHabit is null after update. Reloading habits (which will clear scores).");
                new LoadHabitsForSpinnerTask(this).execute();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity destroyed.");
    }
}
