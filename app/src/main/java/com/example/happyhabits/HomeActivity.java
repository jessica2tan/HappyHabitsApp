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
import androidx.core.content.ContextCompat; // For getting color for toggle
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.database.DummyData;
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;

// NEW and UPDATED imports for BottomAppBar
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

    // --- Updated for BottomAppBar ---
    private BottomAppBar bottomAppBar;
    private BottomNavigationView bottomNavViewInBar; // This is the BottomNavigationView inside the BottomAppBar
    private FloatingActionButton fabAddData;
    // --- End of BottomAppBar updates ---

    private ImageView imageViewAIConvNav;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView; // For the side navigation drawer
    private Toolbar toolbar;
    private TextView textViewWelcome;


    // Implementation for the RecyclerView click listener
    @Override
    public void onHabitClick(Habit clickedHabit) { // Changed parameter to Habit object for clarity
        if (clickedHabit != null) {
            Log.d(TAG, "Habit clicked: " + clickedHabit.getName() + " with ID: " + clickedHabit.getId());
            Intent intent = new Intent(HomeActivity.this, AddDataActivity.class);
            // Assuming AddDataActivity can handle being launched with a specific habit selected
            intent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, clickedHabit.getId());
            startActivity(intent);
        } else {
            Log.e(TAG, "Clicked habit is null from RecyclerView.");
            Toast.makeText(this, "Error: Could not get habit details.", Toast.LENGTH_SHORT).show();
        }
    }

    // Overloaded onHabitClick from interface, if needed for direct position click (less common now)
    @Override
    public void onHabitClick(int position) {
        if (habitList != null && position >= 0 && position < habitList.size()) {
            Habit clickedHabit = habitList.get(position);
            onHabitClick(clickedHabit); // Call the other onHabitClick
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
            Log.d(TAG, "onCreate: setContentView(R.layout.activity_home) - SUCCESS");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: setContentView FAILED. Check activity_home.xml.", e);
            Toast.makeText(this, "Error loading layout.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        textViewWelcome = findViewById(R.id.textViewWelcome);

        if (textViewWelcome != null) {
            // Load the custom font family for Cormorant Garamond
            Typeface typeface = ResourcesCompat.getFont(this, R.font.cormorant_garamond_family);

            // Apply the typeface to the TextView
            textViewWelcome.setTypeface(typeface, Typeface.BOLD);
            Log.d(TAG, "onCreate: Custom font applied to textViewWelcome programmatically.");
        } else {
            Log.e(TAG, "onCreate: textViewWelcome (ID R.id.textViewWelcome) not found in layout. Cannot apply custom font.");
            // You might want to add a Toast here for debugging on device
            // Toast.makeText(this, "Error: Welcome text view not found.", Toast.LENGTH_SHORT).show();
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

        // --- Toolbar and Navigation Drawer Setup ---
        toolbar = findViewById(R.id.toolbar); // Make sure R.id.toolbar exists in your activity_home.xml
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout); // Make sure R.id.drawer_layout exists
        navigationView = findViewById(R.id.nav_view);   // Make sure R.id.nav_view exists

        if (navigationView != null) {
            // Get the header view from the NavigationView.
            // Assuming nav_header.xml is the first (and likely only) header added to the NavigationView.
            View headerView = navigationView.getHeaderView(0); // Get the first header view

            if (headerView != null) {
                // Now find the TextView within that header view using its new ID
                TextView navHeaderTitle = headerView.findViewById(R.id.navHeaderTitle);

                if (navHeaderTitle != null) {
                    // Load the custom font family
                    Typeface typeface = ResourcesCompat.getFont(this, R.font.cormorant_garamond_family);

                    // Apply the typeface
                    // Use Typeface.NORMAL or Typeface.BOLD depending on your preference
                    // Since you want bold, we'll use Typeface.BOLD
                    navHeaderTitle.setTypeface(typeface, Typeface.BOLD); // Apply bold style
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
            toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold)); // Use ContextCompat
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
                        // This might be the same as the FAB's action now.
                        // Consider if this drawer item is still needed or should point to AddDataActivity.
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
                    finish(); // Or super.handleOnBackPressed() if you have other back press logic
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

        // --- RecyclerView Setup ---
        recyclerViewHomeHabits = findViewById(R.id.recyclerViewHomeHabits); // Ensure this ID is in your layout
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


        // --- NEW BottomAppBar, FAB, and nested BottomNavigationView Setup ---
        bottomAppBar = findViewById(R.id.bottom_app_bar); // ID from your updated layout
        bottomNavViewInBar = findViewById(R.id.bottom_navigation_view_in_bar); // ID from your updated layout
        fabAddData = findViewById(R.id.fab_add_data); // ID from your updated layout

        if (fabAddData != null) {
            fabAddData.setOnClickListener(v -> {
                Log.d(TAG, "FAB (Record Data) clicked");
                try {
                    startActivity(new Intent(HomeActivity.this, AddDataActivity.class));
                } catch (Exception e) {
                    Log.e(TAG, "Failed to start AddDataActivity for Record Data from FAB", e);
                    Toast.makeText(HomeActivity.this, "Error opening Record Data.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.e(TAG, "FAB (fab_add_data) not found. FAB click will not work.");
        }

        if (bottomNavViewInBar != null) {
            Log.d(TAG, "onCreate: bottomNavViewInBar (nested in BottomAppBar) FOUND.");
            // Optional: Remove ripple effect if you have a placeholder item or want no ripple on the bar items
            // bottomNavViewInBar.setItemRippleColor(null);


            bottomNavViewInBar.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                // Assuming your menu items in res/menu/bottom_navigation_menu.xml are:
                // R.id.navigation_home
                // R.id.navigation_record_data_placeholder (or similar ID for the placeholder)
                // R.id.navigation_add_habit

                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav: Home clicked");
                    // If you use fragments, navigate to HomeFragment
                    // For now, it just logs, as you might already be on Home.
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked");
                    try {
                        startActivity(new Intent(HomeActivity.this, AddHabitActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddHabitActivity from BottomNav", e);
                        Toast.makeText(HomeActivity.this, "Error opening Add Habit.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                // If you have a placeholder, R.id.navigation_record_data_placeholder,
                // you might want to return false or do nothing for its click.
                // For example, if your placeholder ID is R.id.navigation_record_data_placeholder:
                // else if (itemId == R.id.navigation_record_data_placeholder) {
                //    Log.d(TAG, "BottomNav: Placeholder item clicked (no action)");
                //    return false; // Don't consider it "selected"
                // }

                return false; // Default case if no item is matched
            });

            // Set the "Home" item as selected by default IF it's not already.
            // This is more for visual indication.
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
        // --- End of NEW BottomAppBar Setup ---

        Log.d(TAG, "onCreate: Finished setup logic. Habits will be loaded in onResume.");
    }

    private void animateHaloImage() {
        if (imageViewAIConvNav == null) return;

        long animationDuration = 1500L;

        imageViewAIConvNav.setAlpha(0f); // Reset for animation start
        imageViewAIConvNav.setScaleX(0.1f);
        imageViewAIConvNav.setScaleY(0.1f);

        imageViewAIConvNav.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotationBy(360f * 3)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .setDuration(animationDuration)
                .withEndAction(() -> Log.d(TAG, "Halo image animation finished."))
                .start();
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

        // Ensure the "Home" item in the new bottom navigation is selected if appropriate.
        // This is important if navigating back to HomeActivity from another activity.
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
            dbHelper = null; // Good practice to nullify after closing
        }
        super.onDestroy();
    }

    // You might not need this if all menu actions are handled by specific listeners
    // (e.g., toolbar menu for drawer, BottomNavigationView for its items).
    // If your Toolbar has other menu items, keep this.
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        // The ActionBarDrawerToggle will handle the nav drawer toggle.
        // If you add other menu items to the toolbar itself, handle them here.
        // Example:
        // if (item.getItemId() == R.id.action_settings) {
        //    // Handle settings click
        //    return true;
        // }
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
                return new ArrayList<>(); // Return empty list, not null
            }
            Log.d(TAG, "LoadHabitsTask: Fetching all habits.");
            try {
                List<Habit> habits = activity.dbHelper.getAllHabits();
                return habits != null ? habits : new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "LoadHabitsTask: Error fetching habits in background.", e);
                return new ArrayList<>(); // Return empty list on error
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
                // activity.habitList.clear(); // Not needed if you are creating new list for adapter
                // activity.habitList.addAll(habits);
                activity.habitAdapter.setHabits(new ArrayList<>(habits)); // Pass a new list to adapter
                Log.d(TAG, "LoadHabitsTask: Adapter data updated for habits.");

                if (habits.isEmpty()) {
                    Log.d(TAG, "LoadHabitsTask: No habits were found or loaded.");
                    // Optionally show a message to the user here (e.g., via a TextView)
                }
            } else {
                Log.e(TAG, "LoadHabitsTask: Received null habits list in onPostExecute.");
                activity.habitAdapter.setHabits(new ArrayList<>()); // Set empty list to adapter
            }
        }
    }
}
