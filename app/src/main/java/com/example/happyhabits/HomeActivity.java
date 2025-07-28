/*

                                 HAPPY HABITS!!
                                ================
by Jessica Tan and Stephen Newcomb
July 29th, 2025
CSCI 5211
PLEASE NOTE 1: This app was created on Android Studio Narwhal | 2025.1.1 Patch 1
               We've noticed you're running Meerkat, and this app may not run on
               older versions of Android Studio

PLEASE NOTE 2: The "Medium Phone" emulator was used through the project, and
               and you'll likely recieve the ideal user experience using this
               same emulator.

PLEASE NOTE 3: We've (intentionally) committed a cardinal sin of programming:
               I've left the API key in the code so you can play around with
               the AI functionality.  I'll delete this key after grades are
               submitted and finalized... and hopefully, we've secured an A ;-)
 */


package com.example.happyhabits;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.adapters.HabitHomeAdapter;
import com.example.happyhabits.database.DummyData;
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;

import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;


import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import androidx.core.content.res.ResourcesCompat;
import android.graphics.Typeface;
import android.widget.TextView;

public class HomeActivity extends AppCompatActivity implements HabitHomeAdapter.OnHabitClickListener {

    private static final String TAG = "HomeActivity_DEBUG";
    private RecyclerView recyclerViewHomeHabits;
    private HabitHomeAdapter habitAdapter;
    private List<Habit> habitList = new ArrayList<>();
    private HabitDbHelper dbHelper;

    private BottomAppBar bottomAppBar;
    private BottomNavigationView bottomNavViewInBar;
    private FloatingActionButton fabHome;

    private ImageView haloLogoAnimate;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView textViewWelcome;


    @Override
    public void onHabitClick(Habit clickedHabit) {
        if (clickedHabit != null) {
            Log.d(TAG, "Habit clicked: " + clickedHabit.getName() + " with ID: " + clickedHabit.getId());
            Intent intent = new Intent(HomeActivity.this, AddDataActivity.class);
            intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, clickedHabit.getId());
            startActivity(intent);
        } else {
            Log.e(TAG, "Clicked habit is null from RecyclerView.");
            Toast.makeText(this, "Error: Could not get habit details.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onHabitClick(int position) {
        if (habitList != null && position >= 0 && position < habitList.size()) {
            Habit clickedHabit = habitList.get(position);
            onHabitClick(clickedHabit);
        } else {
            Log.w(TAG, "onHabitClick by position: Invalid position or habitList is null/empty. Position: " + position);
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting");

        try {
            setContentView(R.layout.activity_home);
            haloLogoAnimate = findViewById(R.id.halo_logo_animate);
            Log.d(TAG, "onCreate: setContentView(R.layout.activity_home) - SUCCESS");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: setContentView FAILED. Check activity_home.xml.", e);
            Toast.makeText(this, "Error loading layout.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        textViewWelcome = findViewById(R.id.textViewWelcome);

        if (textViewWelcome != null) {
            Typeface typeface = ResourcesCompat.getFont(this, R.font.cormorant_garamond_family);
            textViewWelcome.setTypeface(typeface, Typeface.BOLD);
            Log.d(TAG, "onCreate: Custom font applied to textViewWelcome programmatically.");
        } else {
            Log.e(TAG, "onCreate: textViewWelcome (ID R.id.textViewWelcome) not found in layout. Cannot apply custom font.");
        }

        dbHelper = new HabitDbHelper(this);
        Log.d(TAG, "onCreate: dbHelper initialized");

        Log.d(TAG, "onCreate: Populating dummy scores (unconditionally for development).");
        try {
            DummyData.populateDummyScores(dbHelper);
            Log.d(TAG, "onCreate: Dummy scores population attempt finished.");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error populating dummy scores.", e);
            Toast.makeText(this, "Error populating dummy data.", Toast.LENGTH_SHORT).show();
        }

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                TextView navHeaderTitle = headerView.findViewById(R.id.navHeaderTitle);
                if (navHeaderTitle != null) {
                    Typeface typeface = ResourcesCompat.getFont(this, R.font.cormorant_garamond_family);
                    navHeaderTitle.setTypeface(typeface, Typeface.BOLD);
                    Log.d(TAG, "onCreate: Custom font applied to navHeaderTitle programmatically with BOLD style.");
                } else {
                    Log.e(TAG, "onCreate: TextView with ID 'navHeaderTitle' not found in nav_header.xml. Check ID.");
                }
            } else {
                Log.e(TAG, "onCreate: Navigation header view is null. Cannot apply font.");
            }
        }

        if (toolbar != null && drawerLayout != null) {
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
            toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        } else {
            Log.e(TAG, "Toolbar or DrawerLayout not found. Navigation drawer will not work correctly.");
        }

        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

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
                        Log.e(TAG, "Failed to start AddDataActivity (Happy Life Score)", e);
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
                } else if (itemId == R.id.nav_edit_data) {
                    try {
                        Log.d(TAG, "Navigation drawer: Edit Data selected from HomeActivity");
                        intent = new Intent(getApplicationContext(), EditDataActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start EditDataActivity", e);
                        Toast.makeText(HomeActivity.this, "Error opening Edit Score Data.", Toast.LENGTH_SHORT).show();
                    }
                }

                if (drawerLayout != null) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
                return true;
            });
        } else {
            Log.e(TAG, "NavigationView (nav_view) not found. Side navigation will not work.");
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

        ImageButton haloChat= findViewById(R.id.halo_chat);
        if (haloChat != null) {
            haloChat.setOnClickListener(new View.OnClickListener() {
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

        bottomAppBar = findViewById(R.id.bottom_app_bar);
        bottomNavViewInBar = findViewById(R.id.bottom_navigation_view_in_bar);
        fabHome = findViewById(R.id.fab_home);

        if (fabHome != null) {
            fabHome.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(HomeActivity.this, HomeActivity.class));
                } catch (Exception e) {
                    Log.e(TAG, "Failed to start HomeActivity from BottomNav", e);
                    Toast.makeText(HomeActivity.this, "Error opening Add Habit.", Toast.LENGTH_SHORT).show();
                }
            });

            if (bottomNavViewInBar != null) {
                Log.d(TAG, "onCreate: bottomNavViewInBar (nested in BottomAppBar) FOUND.");

                bottomNavViewInBar.setOnItemSelectedListener(item -> {
                    int itemId = item.getItemId();

                    Log.d(TAG, "FAB (Record Data) clicked");
                    if (itemId == R.id.navigation_record_data)
                        try {
                            startActivity(new Intent(HomeActivity.this, AddDataActivity.class));
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to start AddDataActivity for Record Data from FAB", e);
                            Toast.makeText(HomeActivity.this, "Error opening Record Data.", Toast.LENGTH_SHORT).show();
                        }
                    else if (itemId == R.id.navigation_add_habit) {
                        Log.d(TAG, "BottomNav: Add Habit clicked");
                        try {
                            startActivity(new Intent(HomeActivity.this, AddHabitActivity.class));
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to start AddHabitActivity from BottomNav", e);
                            Toast.makeText(HomeActivity.this, "Error opening Add Habit.", Toast.LENGTH_SHORT).show();
                        }
                        return true;
                    }

                    return false;
                });

                if (bottomNavViewInBar.getSelectedItemId() != R.id.navigation_home) {
                    if (bottomNavViewInBar.getMenu().findItem(R.id.navigation_home) != null) {
                        bottomNavViewInBar.setSelectedItemId(R.id.navigation_home);
                    } else {
                        Log.w(TAG, "navigation_home ID not found in bottomNavViewInBar menu.");
                    }
                }

            } else {
                Log.w(TAG, "onCreate: bottomNavViewInBar (nested) NOT FOUND. Bottom navigation will not work as expected.");
            }
            Log.d(TAG, "onCreate: Finished setup logic. Habits will be loaded in onResume.");
        }
    }

    private void animateHaloImage() {
        if (haloLogoAnimate == null) return;

        long animationDuration = 2500L;

        haloLogoAnimate.setAlpha(0f);
        haloLogoAnimate.setScaleX(0.1f);
        haloLogoAnimate.setScaleY(0.1f);

        haloLogoAnimate.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotationBy(360f * 3)
                .setInterpolator(new OvershootInterpolator(3.25f))
                .setDuration(animationDuration)
                .withEndAction(() -> Log.d(TAG, "Halo image animation finished."))
                .start();
    }


    @Override
    protected void onResume() {
        super.onResume();
        animateHaloImage();
        Log.d(TAG, "onResume: Attempting to load habits for RecyclerView");
        if (recyclerViewHomeHabits != null && habitAdapter != null) {
            loadHabits();
        } else {
            Log.w(TAG, "onResume: Skipping loadHabits because RecyclerView or Adapter is null.");
        }

        if (bottomNavViewInBar != null && bottomNavViewInBar.getSelectedItemId() != R.id.navigation_home) {
            if (bottomNavViewInBar.getMenu().findItem(R.id.navigation_home) != null) {
                bottomNavViewInBar.setSelectedItemId(R.id.navigation_home);
                Log.d(TAG, "onResume: Set bottomNavViewInBar to Home.");
            }
        }
    }

    private void loadHabits() {
        Log.d(TAG, "loadHabits: Called. Executing LoadHabitsTask.");
        new LoadHabitsTask(this).execute();
    }


    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: Closing dbHelper if not null.");
        if (dbHelper != null) {
            dbHelper.close();
            dbHelper = null;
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
                Log.w(TAG, "LoadHabitsTask: Activity/dbHelper null in doInBackground.");
                return new ArrayList<>();
            }
            Log.d(TAG, "LoadHabitsTask: Fetching all habits.");
            try {
                List<Habit> habits = activity.dbHelper.getAllHabits();
                return habits != null ? habits : new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "LoadHabitsTask: Error fetching habits in background.", e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Habit> habits) {
            HomeActivity activity = activityReference.get();
            if (activity == null || activity.isFinishing()) {
                Log.w(TAG, "LoadHabitsTask: Activity null or finishing in onPostExecute.");
                return;
            }
            if (activity.habitAdapter == null) {
                Log.e(TAG, "LoadHabitsTask: habitAdapter is null. Cannot update UI.");
                return;
            }

            Log.d(TAG, "LoadHabitsTask: Habits loaded. Count: " + (habits != null ? habits.size() : "null list"));
            if (habits != null) {
                activity.habitAdapter.setHabits(new ArrayList<>(habits));
                Log.d(TAG, "LoadHabitsTask: Adapter data updated for habits.");

                if (habits.isEmpty()) {
                    Log.d(TAG, "LoadHabitsTask: No habits were found or loaded.");
                }
            } else {
                Log.e(TAG, "LoadHabitsTask: Received null habits list in onPostExecute.");
                activity.habitAdapter.setHabits(new ArrayList<>());
            }
        }
    }
}
