package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.database.DummyData;
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements HabitHomeAdapter.OnHabitClickListener {

    private static final String TAG = "HomeActivity_DEBUG";
    private RecyclerView recyclerViewHomeHabits;
    private HabitHomeAdapter habitAdapter;
    private List<Habit> habitList = new ArrayList<>();
    private HabitDbHelper dbHelper;
    private BottomNavigationView bottomNavigationView;

    private Button backendTestButton;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting");

        try {
            setContentView(R.layout.activity_home);
            Log.d(TAG, "onCreate: setContentView(R.layout.activity_home) - SUCCESS");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: setContentView FAILED. Check activity_home.xml.", e);
            Toast.makeText(this, "Error loading layout.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        dbHelper = new HabitDbHelper(this);
        Log.d(TAG, "onCreate: dbHelper initialized");

        // --- START: Unconditional Dummy Data Population (FOR DEVELOPMENT ONLY) ---
        // WARNING: This will load dummy data EVERY TIME HomeActivity is created.
        // This is suitable for development to ensure data is present.
        // Your DummyData.populateDummyScores method should ideally check if data
        // already exists to avoid duplication or errors.
        // REMEMBER TO REMOVE OR GUARD THIS FOR RELEASE BUILDS.
        Log.d(TAG, "onCreate: Populating dummy scores (unconditionally for development).");
        try {
            DummyData.populateDummyScores(dbHelper);
            Log.d(TAG, "onCreate: Dummy scores population attempt finished.");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error populating dummy scores.", e);
            Toast.makeText(this, "Error populating dummy data.", Toast.LENGTH_SHORT).show();
        }
        // --- END: Unconditional Dummy Data Population ---


        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.nav_tutorial) {
                    try {
                        startActivity(new Intent(getApplicationContext(), TrainingActivity1.class));
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start TrainingActivity1", e);
                        Toast.makeText(HomeActivity.this, "Error opening tutorial.", Toast.LENGTH_SHORT).show();
                    }
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        backendTestButton = findViewById(R.id.bttn_backEndTest);
        if (backendTestButton != null) {
            backendTestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Back-end test button clicked");
                    Intent intent = new Intent(HomeActivity.this, BackendTestHabitTableActivity.class);
                    startActivity(intent);
                }
            });
            Log.d(TAG, "onCreate: backendTestButton listener set.");
        } else {
            Log.e(TAG, "onCreate: Button with ID 'bttn_backEndTest' not found in activity_home.xml.");
        }

        recyclerViewHomeHabits = findViewById(R.id.recyclerViewHomeHabits);
        if (recyclerViewHomeHabits == null) {
            Log.e(TAG, "onCreate: recyclerViewHomeHabits NOT FOUND. RecyclerView will not work.");
            Toast.makeText(this, "Error: Habit display area not found.", Toast.LENGTH_LONG).show();
        } else {
            Log.d(TAG, "onCreate: recyclerViewHomeHabits FOUND.");
            habitAdapter = new HabitHomeAdapter(this, habitList, this);
            Log.d(TAG, "onCreate: HabitHomeAdapter initialized.");
            recyclerViewHomeHabits.setLayoutManager(new GridLayoutManager(this, 3));
            Log.d(TAG, "onCreate: LayoutManager set.");
            recyclerViewHomeHabits.setAdapter(habitAdapter);
            Log.d(TAG, "onCreate: Adapter set.");
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation_home);
        if (bottomNavigationView != null) {
            Log.d(TAG, "onCreate: bottomNavigationView FOUND.");
            if (bottomNavigationView.getMenu().size() > 0) {
                bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            } else {
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty. Check app:menu attribute or menu file.");
            }

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_profile) {
                    Log.d(TAG, "BottomNav: Profile clicked");
                    Toast.makeText(HomeActivity.this, "Profile Clicked (Not Implemented)", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav: Home clicked (already here)");
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked");
                    startActivity(new Intent(getApplicationContext(), AddHabitActivity.class));
                    return true;
                }
                return false;
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationView NOT FOUND. This might be intentional.");
        }

        Log.d(TAG, "onCreate: Finished setup logic. Habits will be loaded in onResume.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Attempting to load habits for RecyclerView");
        if (recyclerViewHomeHabits != null && habitAdapter != null) {
            loadHabits();
        } else {
            Log.w(TAG, "onResume: Skipping loadHabits because RecyclerView or Adapter is null.");
        }
    }

    private void loadHabits() {
        Log.d(TAG, "loadHabits: Called. Executing LoadHabitsTask.");
        new LoadHabitsTask(this).execute();
    }

    private static class LoadHabitsTask extends AsyncTask<Void, Void, List<Habit>> {
        private WeakReference<HomeActivity> activityReference;

        LoadHabitsTask(HomeActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                Log.w(TAG, "HomeActivity.LoadHabitsTask: Activity/dbHelper null in doInBackground.");
                return null;
            }
            Log.d(TAG, "HomeActivity.LoadHabitsTask: Fetching all habits.");
            return activity.dbHelper.getAllHabits();
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.w(TAG, "HomeActivity.LoadHabitsTask: Activity null in onPostExecute.");
                return;
            }
            if (activity.habitAdapter == null) {
                Log.e(TAG, "HomeActivity.LoadHabitsTask: habitAdapter is null. Cannot update UI.");
                return;
            }
            if (habits != null) {
                Log.d(TAG, "HomeActivity.LoadHabitsTask: Habits loaded. Count: " + habits.size());
                activity.habitList.clear();
                activity.habitList.addAll(habits);
                activity.habitAdapter.setHabits(activity.habitList); // Use the updated method name if you changed it
                Log.d(TAG, "HomeActivity.LoadHabitsTask: Adapter data updated for habits.");
            } else {
                Log.e(TAG, "HomeActivity.LoadHabitsTask: Failed to load habits (habits list is null).");
                if (activity.getApplicationContext() != null) {
                    Toast.makeText(activity, "Could not load habits.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void onHabitClick(Habit habit) {
        Toast.makeText(this, "Clicked on: " + habit.getName(), Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Habit clicked: ID = " + habit.getId() + ", Name = " + habit.getName());
        // TODO: Implement navigation to a screen where you can view scores for this habit.
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: Closing dbHelper if not null.");
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}