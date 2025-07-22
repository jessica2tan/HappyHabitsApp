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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_data);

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
            toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }


        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;
                if (itemId == R.id.nav_home) {
                    intent = new Intent(getApplicationContext(), HomeActivity.class);
                } else if (itemId == R.id.nav_add_habit) {
                    intent = new Intent(getApplicationContext(), AddHabitActivity.class);
                } else if (itemId == R.id.nav_add_score) {
                    intent = new Intent(getApplicationContext(), AddDataActivity.class);
                } else if (itemId == R.id.nav_edit_data) {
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
                        Toast.makeText(EditDataActivity.this, "Error opening " + item.getTitle(), Toast.LENGTH_SHORT).show();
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
                    Intent intent = new Intent(EditDataActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(EditDataActivity.this, "Error opening Home.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (bottomNavViewInBar != null) {
            bottomNavViewInBar.setOnItemSelectedListener(item -> {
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
                boolean isHintSelected = false;
                if (parent.getAdapter().getCount() > 0 && parent.getItemAtPosition(0) instanceof String) {
                    isHintSelected = (position == 0 && "Select a Habit to View Scores".equals(parent.getItemAtPosition(0).toString()));
                }

                if (isHintSelected) {
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                } else if (!habitList.isEmpty()) {
                    int actualHabitIndex = position -1;

                    if (actualHabitIndex >= 0 && actualHabitIndex < habitList.size()) {
                        selectedHabit = habitList.get(actualHabitIndex);
                        loadScoresForHabit(String.valueOf(selectedHabit.getId()));
                    } else {
                        selectedHabit = null;
                        currentScoresList.clear();
                        if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                    }
                } else {
                    selectedHabit = null;
                    currentScoresList.clear();
                    if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedHabit = null;
                currentScoresList.clear();
                if (editScoreAdapter != null) editScoreAdapter.setScores(new ArrayList<>());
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
                return new ArrayList<>();
            }
            try {
                return activity.dbHelper.getAllHabits();
            } catch (Exception e) {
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
            habitNames.add("Select a Habit to View Scores");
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
            this.currentScoresList.clear();
            if (this.editScoreAdapter != null) {
                this.editScoreAdapter.setScores(new ArrayList<>());
            }
            return;
        }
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
                return new ArrayList<>();
            }

            if (habitIdToLoadString == null || habitIdToLoadString.trim().isEmpty()) {
                return new ArrayList<>();
            }

            try {
                int numericHabitId = Integer.parseInt(habitIdToLoadString.trim());
                if (numericHabitId <= 0) {
                    return new ArrayList<>();
                }
                return activity.dbHelper.getScoresForHabit(numericHabitId);

            } catch (NumberFormatException e) {
                return new ArrayList<>();
            } catch (Exception e) {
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
            } else {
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
        Intent intent = new Intent(this, UpdateScoreActivity.class);
        intent.putExtra(UpdateScoreActivity.EXTRA_SCORE_ID, habitScore.getScoreId());
        if (UpdateScoreActivity.EXTRA_HABIT_ID_FK != null) {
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
                if (activity.editScoreAdapter != null && activity.currentScoresList != null &&
                        positionInAdapter >= 0 && positionInAdapter < activity.currentScoresList.size() &&
                        activity.currentScoresList.get(positionInAdapter).getScoreId() == scoreIdToDelete) {

                    activity.currentScoresList.remove(positionInAdapter);
                    activity.editScoreAdapter.notifyItemRemoved(positionInAdapter);
                } else {
                    if (activity.selectedHabit != null) {
                        activity.loadScoresForHabit(String.valueOf(activity.selectedHabit.getId()));
                    } else {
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
            if (selectedHabit != null) {
                loadScoresForHabit(String.valueOf(selectedHabit.getId()));
            } else {
                new LoadHabitsForSpinnerTask(this).execute();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
