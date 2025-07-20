package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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

    private ImageView imageViewAIConvNav;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    public void onHabitClick(int position) {

        if (habitList != null && position >= 0 && position < habitList.size()) {
            Habit clickedHabit = habitList.get(position);
            Log.d(TAG, "Habit clicked: " + clickedHabit.getName() + " at position " + position);

            Toast.makeText(this, "Clicked: " + clickedHabit.getName(), Toast.LENGTH_SHORT).show();
        } else {
            Log.w(TAG, "onHabitClick: Invalid position or habitList is null/empty. Position: " + position);
        }
    }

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

        // Dummy data for development
        Log.d(TAG, "onCreate: Populating dummy scores (unconditionally for development).");
        try {
            DummyData.populateDummyScores(dbHelper);
            Log.d(TAG, "onCreate: Dummy scores population attempt finished.");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error populating dummy scores.", e);
            Toast.makeText(this, "Error populating dummy data.", Toast.LENGTH_SHORT).show();
        }
        // End dummy data


        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        navigationView = findViewById(R.id.nav_view);

        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
                toggle.getDrawerArrowDrawable().setColor(getColor(R.color.white));
        if (toolbar.getNavigationIcon() != null) {
            drawerLayout.addDrawerListener(toggle);
        }
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                Intent intent = null; // Declare intent here to be used by multiple branches

                if (itemId == R.id.nav_tutorial) {
                    try {
                        intent = new Intent(getApplicationContext(), TrainingActivity1.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start TrainingActivity1", e);
                        Toast.makeText(HomeActivity.this, "Error opening tutorial.", Toast.LENGTH_SHORT).show();
                    }
                } else if (itemId == R.id.nav_halo_chat) {
                    try {
                        intent = new Intent(getApplicationContext(), AIConvActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AI Conversation Activity", e);
                        Toast.makeText(HomeActivity.this, "Error opening AI Conversation Activity.", Toast.LENGTH_SHORT).show();
                    }
                } else if (itemId == R.id.nav_add_score) {
                    try {
                        intent = new Intent(getApplicationContext(), AddDataActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddDataActivity (Happy Life Score)", e); // Clarified log
                        Toast.makeText(HomeActivity.this, "Error opening Happy Life Score Activity.", Toast.LENGTH_SHORT).show();
                    }
                } else if (itemId == R.id.nav_add_habit) {
                    try {
                        intent = new Intent(getApplicationContext(), AddHabitActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start Add Habit Activity", e);
                        Toast.makeText(HomeActivity.this, "Error opening Add Habit Activity.", Toast.LENGTH_SHORT).show();
                    }
                } else if (itemId == R.id.nav_reminders_pi) {
                    try {
                        Log.d(TAG, "Navigation drawer: Reminders & PI selected");
                        intent = new Intent(getApplicationContext(), RemindandPIActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start RemindandPIActivity", e);
                        Toast.makeText(HomeActivity.this, "Error opening Reminders & PI.", Toast.LENGTH_SHORT).show();
                    }
                }
                else if (itemId == R.id.nav_edit_data) {
                    try {
                        Log.d(TAG, "Navigation drawer: Edit Data selected from HomeActivity");
                        intent = new Intent(getApplicationContext(), EditDataActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start EditDataActivity", e);
                        Toast.makeText(HomeActivity.this, "Error opening Edit Score Data.", Toast.LENGTH_SHORT).show();
                    }
                }

                drawerLayout.closeDrawer(GravityCompat.START);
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

        FloatingActionButton haloFab = findViewById(R.id.halo_fab);
        if (haloFab != null) {
            haloFab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "AI Conversation image clicked");
                    try {
                        Intent intent = new Intent(HomeActivity.this, AIConvActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AIConvActivity", e);
                        Toast.makeText(HomeActivity.this, "Error opening AI Conversation.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            Log.d(TAG, "onCreate: imageViewAIConvNav listener set.");

            imageViewAIConvNav = findViewById(R.id.imageViewAIConvNav);
            // FUN ANIMATIONS!!!
            imageViewAIConvNav.setAlpha(0f);
            imageViewAIConvNav.setScaleX(0.1f);
            imageViewAIConvNav.setScaleY(0.1f);
            imageViewAIConvNav.post(new Runnable() {
                @Override
                public void run() {
                    animateHaloImage();
                }
            });

        } else {
            Log.e(TAG, "onCreate: ImageView with ID 'imageViewAIConvNav' not found in activity_home.xml.");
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
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty. Check app:menu attribute or menu file (res/menu/bottom_navigation_menu.xml).");
            }
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav: Home clicked (already here or navigating to Home)");
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    Log.d(TAG, "BottomNav: Record Data clicked");
                    try {
                        startActivity(new Intent(HomeActivity.this, AddDataActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddDataActivity for Record Data", e);
                        Toast.makeText(HomeActivity.this, "Error opening Record Data.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked");
                    try {
                        startActivity(new Intent(HomeActivity.this, AddHabitActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddHabitActivity", e);
                        Toast.makeText(HomeActivity.this, "Error opening Add Habit.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            });

        } else {
            Log.w(TAG, "onCreate: bottomNavigationView NOT FOUND. This might be intentional if not used in this layout.");
        }

        Log.d(TAG, "onCreate: Finished setup logic. Habits will be loaded in onResume.");
    }

    private void animateHaloImage() {
        if (imageViewAIConvNav == null) return;

        long animationDuration = 1500L; // 1.5 seconds

        imageViewAIConvNav.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotationBy(360f * 3) // Spin 3 full circles
                .setInterpolator(new OvershootInterpolator(1.5f))
                .setDuration(animationDuration)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        Log.d(TAG, "Halo image animation finished.");
                    }
                })
                .start();
    }
    // No more fun - animations over

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Attempting to load habits for RecyclerView");
        if (recyclerViewHomeHabits != null && habitAdapter != null) {
            loadHabits();
        } else {
            Log.w(TAG, "onResume: Skipping loadHabits because RecyclerView or Adapter is null.");
        }

        if (bottomNavigationView != null && bottomNavigationView.getSelectedItemId() != R.id.navigation_home) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_home);
        }
    }

    private void loadHabits() {
        Log.d(TAG, "loadHabits: Called. Executing LoadHabitsTask.");
        new LoadHabitsTask(this).execute();
    }

    @Override
    public void onHabitClick(Habit clickedHabit) {
        if (clickedHabit != null) {
            Log.d(TAG, "Habit clicked: " + clickedHabit.getName() + " with ID: " + clickedHabit.getId());
            Intent intent = new Intent(HomeActivity.this, AddDataActivity.class);
            intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, clickedHabit.getId());
            intent.putExtra("HABIT_NAME", clickedHabit.getName());
            startActivity(intent);
        } else {
            Log.e(TAG, "Clicked habit is null.");
            Toast.makeText(this, "Error: Could not get habit details.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: Closing dbHelper if not null.");
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return super.onOptionsItemSelected(item);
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
                return new ArrayList<>();
            }
            Log.d(TAG, "HomeActivity.LoadHabitsTask: Fetching all habits.");
            try {
                List<Habit> habits = activity.dbHelper.getAllHabits();
                return habits != null ? habits : new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "HomeActivity.LoadHabitsTask: Error fetching habits in background.", e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.w(TAG, "HomeActivity.LoadHabitsTask: Activity null or finishing in onPostExecute.");
                return;
            }
            if (activity.habitAdapter == null) {
                Log.e(TAG, "HomeActivity.LoadHabitsTask: habitAdapter is null. Cannot update UI.");
                return;
            }

            Log.d(TAG, "HomeActivity.LoadHabitsTask: Habits loaded. Count: " + habits.size());
            activity.habitList.clear();
            activity.habitList.addAll(habits);
            activity.habitAdapter.setHabits(new ArrayList<>(activity.habitList));
            Log.d(TAG, "HomeActivity.LoadHabitsTask: Adapter data updated for habits.");

            if (habits.isEmpty() && activity.getApplicationContext() != null) {
                Log.d(TAG, "HomeActivity.LoadHabitsTask: No habits were found or loaded.");
            }
        }
    }
}
