package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View; // Import View
import android.widget.Button; // Import Button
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

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements HabitHomeAdapter.OnHabitClickListener {

    private static final String TAG = "HomeActivity_DEBUG"; // Consistent debug tag
    private RecyclerView recyclerViewHomeHabits;
    private HabitHomeAdapter habitAdapter;
    private List<Habit> habitList = new ArrayList<>();
    private HabitDbHelper dbHelper;
    private BottomNavigationView bottomNavigationView; // Keep if used

    private Button backendTestButton; // ADDED: Button from MainActivity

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
            finish(); // Critical error if layout fails
            return;
        }

        dbHelper = new HabitDbHelper(this);
        Log.d(TAG, "onCreate: dbHelper initialized");

        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        navigationView = findViewById(R.id.nav_view);

        // Create an ActionBarDrawerToggle to handle
        // the drawer's open/close state
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);

        // Add the toggle as a listener to the DrawerLayout
        drawerLayout.addDrawerListener(toggle);

        // Synchronize the toggle's state with the linked DrawerLayout
        toggle.syncState();

        // Set a listener for when an item in the NavigationView is selected
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                // Handle the selected item based on its ID
                if (item.getItemId() == R.id.nav_tutorial) {
                    try {
                        startActivity(new Intent(getApplicationContext(), TrainingActivity1.class));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }

                // Close the drawer after selection
                drawerLayout.closeDrawers();
                // Indicate that the item selection has been handled
                return true;
            }

            // Called when an item in the NavigationView is selected.
        });

        // Add a callback to handle the back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            // Called when the back button is pressed.
            @Override
            public void handleOnBackPressed() {
                // Check if the drawer is open
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    // Close the drawer if it's open
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Finish the activity if the drawer is closed
                    finish();
                }
            }
        });


        // --- Setup for "Back-end tests" Button ---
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
        // --- End of "Back-end tests" Button Setup ---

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
            // Ensure R.id.navigation_home exists in your menu/bottom_navigation_menu.xml
            // Check if menu is set for bottomNavigationView in XML: app:menu="@menu/bottom_navigation_menu"
            if (bottomNavigationView.getMenu().size() > 0) { // Check if menu is populated
                bottomNavigationView.setSelectedItemId(R.id.navigation_home); // Potential crash if menu empty or ID not found
            } else {
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty. Check app:menu attribute or menu file.");
            }

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_profile) {
                    Log.d(TAG, "BottomNav: Profile clicked");
                    Toast.makeText(HomeActivity.this, "Profile Clicked (Not Implemented)", Toast.LENGTH_SHORT).show();
                    // Example: startActivity(new Intent(getApplicationContext(), UserProfileActivity.class));
                    return true;
                } else if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav: Home clicked (already here)");
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked");
                    startActivity(new Intent(getApplicationContext(), AddHabitActivity.class));
                    // overridePendingTransition(0,0); // Optional
                    return true;
                }
                return false;
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationView NOT FOUND. This might be intentional.");
        }


        // --- Database Operations Examples (from MainActivity) ---
        // Decide if you want these to run every time HomeActivity starts
        // For testing, it's fine. For production, these are usually triggered by user actions.
        // new OldLoadHabitsTaskForMainActivity(this).execute(); // Renamed to avoid confusion
        // new InsertHabitTask(this, "Morning Jog", "bar", "Track daily morning jogs.", "Jog for 30 minutes daily.").execute();
        // new InsertScoreTask(this, 1, "Happy Life Tracker", 1, "Felt positive and productive!").execute();

        Log.d(TAG, "onCreate: Finished");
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
        new LoadHabitsTask(this).execute(); // This is the AsyncTask defined within HomeActivity
    }

    // AsyncTask to load habits for HomeActivity's RecyclerView (already in HomeActivity)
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
                activity.habitAdapter.setHabits(activity.habitList); // Assumes setHabits calls notifyDataSetChanged()
                Log.d(TAG, "HomeActivity.LoadHabitsTask: Adapter data updated.");
            } else {
                Log.e(TAG, "HomeActivity.LoadHabitsTask: Failed to load habits (habits list is null).");
                if (activity.getApplicationContext() != null) { // Check context before Toast
                    Toast.makeText(activity, "Could not load habits.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // Implementation of the click listener from the adapter (already in HomeActivity)
    @Override
    public void onHabitClick(Habit habit) {
        Toast.makeText(this, "Clicked on: " + habit.getName(), Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Habit clicked: ID = " + habit.getId() + ", Name = " + habit.getName());
        // TODO: Implement navigation or action for habit click
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: Closing dbHelper if not null.");
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    // --- ASYNC TASKS THAT WERE ORIGINALLY IN MainActivity ---
    // You can keep these here if HomeActivity needs to trigger these specific
    // detailed logging tasks, or remove them if their functionality is covered
    // or not needed directly from HomeActivity on launch.
    // The LoadHabitsTask above is for populating the RecyclerView.
    // The tasks below were for more verbose logging in MainActivity.

    // Example: AsyncTask for Loading Habits with detailed score loading (from old MainActivity)
    // If you need this specific logging behavior triggered from HomeActivity, keep it.
    // Otherwise, the LoadHabitsTask above is sufficient for the RecyclerView.
    /*
    private static class OldLoadHabitsTaskForMainActivity extends AsyncTask<Void, Void, List<Habit>> {
        private WeakReference<HomeActivity> activityReference; // Changed to HomeActivity

        OldLoadHabitsTaskForMainActivity(HomeActivity context) { // Changed to HomeActivity
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected List<Habit> doInBackground(Void... voids) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            return activity.dbHelper.getAllHabits();
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }
            if (habits != null) {
                if (habits.isEmpty()) {
                    Log.i(TAG, "OldLoadHabitsTask: No habits found in the database.");
                } else {
                    Log.i(TAG, "OldLoadHabitsTask: --- Loaded Habits (" + habits.size() + ") ---");
                    for (Habit habit : habits) {
                        Log.d(TAG, "OldLoadHabitsTask: Habit: ID=" + habit.getId() + ", Name=" + habit.getName());
                        new OldLoadScoresTaskForMainActivity(activity, habit.getId()).execute(); // Chain loading scores
                    }
                }
            } else {
                Log.e(TAG, "OldLoadHabitsTask: Failed to load habits or dbHelper was null.");
            }
        }
    }

    private static class OldLoadScoresTaskForMainActivity extends AsyncTask<Void, Void, List<HabitScore>> {
        private WeakReference<HomeActivity> activityReference; // Changed to HomeActivity
        private int habitId;

        OldLoadScoresTaskForMainActivity(HomeActivity context, int habitId) { // Changed to HomeActivity
            activityReference = new WeakReference<>(context);
            this.habitId = habitId;
        }

        @Override
        protected List<HabitScore> doInBackground(Void... voids) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing() || activity.dbHelper == null) {
                return null;
            }
            return activity.dbHelper.getScoresForHabit(habitId);
        }

        @Override
        protected void onPostExecute(List<HabitScore> scores) {
            // Log scores as before
            if (scores != null) {
                Log.d(TAG, "OldLoadScoresTask: --- Scores for Habit ID " + habitId + " (" + scores.size() + ") ---");
                // ... (rest of the logging for scores) ...
            }
        }
    }
    */
    // You would also move InsertHabitTask and InsertScoreTask here if HomeActivity needs to directly trigger them.
    // For now, I'll assume they are triggered from other parts of your app (e.g., AddHabitActivity).
}