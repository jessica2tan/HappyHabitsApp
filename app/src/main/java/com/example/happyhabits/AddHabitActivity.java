package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddHabitActivity extends AppCompatActivity {

    private static final String TAG = "AddHabitActivity";

    // Views for habit form
    private EditText editTextHabitName;
    private Spinner spinnerHabitViz;
    private EditText editTextHabitDescription;
    private EditText editTextHabitGoal;
    private Spinner spinnerHabitIcon;
    private ImageView imageViewIconPreview;
    private Button buttonSaveHabit;
    private Button buttonCancelAddHabit;

    // Database Helper
    private HabitDbHelper dbHelper;

    // Data for spinners and habit state
    private List<String> availableIconNames;
    private String selectedIconName = null;
    private String selectedVizType = null;
    private String[] vizTypesArray;

    // Intent Extra and Habit ID
    public static final String EXTRA_EDIT_HABIT_ID = "EDIT_HABIT_ID";
    private int currentHabitId = -1;

    // Drawer Layout components
    private DrawerLayout drawerLayoutAddHabit;
    private NavigationView navigationViewAddHabit;
    private Toolbar toolbarAddHabit;
    private ActionBarDrawerToggle drawerToggle;
    private BottomNavigationView bottomNavigationViewAddHabit;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        dbHelper = new HabitDbHelper(this);

        // --- Initialize Toolbar and Drawer ---
        toolbarAddHabit = findViewById(R.id.toolbar_add_habit);
        setSupportActionBar(toolbarAddHabit);

        drawerLayoutAddHabit = findViewById(R.id.drawer_add_habit);
        navigationViewAddHabit = findViewById(R.id.nav_view_add_habit);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutAddHabit,
                toolbarAddHabit,
                R.string.nav_open,
                R.string.nav_close
        );
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, android.R.color.white));

        drawerLayoutAddHabit.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        setupDrawerContent(navigationViewAddHabit);
        // --- End of Toolbar and Drawer Initialization ---

        // --- Initialize Habit Form Views ---
        editTextHabitName = findViewById(R.id.editTextHabitName);
        editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
        editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
        spinnerHabitIcon = findViewById(R.id.spinnerHabitIcon);
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);
        spinnerHabitViz = findViewById(R.id.spinnerHabitViz);

        if (spinnerHabitViz == null) {
            Log.e(TAG, "FATAL ERROR: spinnerHabitViz not found. Check R.id.spinnerHabitViz in activity_add_habit.xml");
            Toast.makeText(this, "Error: Visualization spinner component is missing.", Toast.LENGTH_LONG).show();
            // finish(); // Consider if this is fatal enough to finish
            // return;
        }
        // --- End of Habit Form Views Initialization ---

        // --- Initialize Spinners and Load Data ---
        setupVizSpinner();
        setupIconSpinner();

        if (getIntent().hasExtra(EXTRA_EDIT_HABIT_ID)) {
            currentHabitId = getIntent().getIntExtra(EXTRA_EDIT_HABIT_ID, -1);
            if (currentHabitId != -1) {
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Habit");
                buttonSaveHabit.setText("Update Habit");
                Log.d(TAG, "Edit mode for Habit ID: " + currentHabitId);
                loadHabitData(currentHabitId);
            } else {
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add New Habit");
                buttonSaveHabit.setText("Save Habit");
                Log.d(TAG, "Add mode (invalid ID received).");
                setDefaultSpinnerSelectionsForAddMode();
            }
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add New Habit");
            buttonSaveHabit.setText("Save Habit");
            Log.d(TAG, "Add mode (no ID received).");
            setDefaultSpinnerSelectionsForAddMode();
        }
        // --- End of Spinner and Data Loading ---

        // --- Button Click Listeners ---
        buttonSaveHabit.setOnClickListener(v -> saveOrUpdateHabit());
        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            finish();
        });
        // --- End of Button Click Listeners ---

        // --- Bottom Navigation View Setup ---
        bottomNavigationViewAddHabit = findViewById(R.id.bottom_navigation_add_habit);
        if (bottomNavigationViewAddHabit != null) {
            Log.d(TAG, "onCreate: bottomNavigationViewAddHabit FOUND.");
            // Set the "Add Habit" item as selected by default for this activity
            if (bottomNavigationViewAddHabit.getMenu().size() > 0) {
                bottomNavigationViewAddHabit.setSelectedItemId(R.id.navigation_add_habit);
            } else {
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty for AddHabitActivity. Check app:menu attribute or menu file.");
            }

            // 2. Set the actions for the bottomnavigation view
            bottomNavigationViewAddHabit.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav (AddHabitActivity): Home clicked");
                    try {
                        Intent intent = new Intent(AddHabitActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish(); // Finish AddHabitActivity when going to Home
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start HomeActivity from BottomNav", e);
                        Toast.makeText(AddHabitActivity.this, "Error opening Home.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    Log.d(TAG, "BottomNav (AddHabitActivity): Record Data clicked");
                    try {
                        // Assuming AddDataActivity is the correct target for "Record Data"
                        startActivity(new Intent(AddHabitActivity.this, AddDataActivity.class));
                        // Consider if you want to finish AddHabitActivity here or allow returning
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddDataActivity for Record Data from BottomNav", e);
                        Toast.makeText(AddHabitActivity.this, "Error opening Record Data.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav (AddHabitActivity): Add Habit clicked (already here)");
                    // Already on this screen, do nothing or perhaps refresh some data if needed
                    return true;
                }
                return false; // Important: return false if the item is not handled
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationViewAddHabit NOT FOUND. This might be intentional if not used in this layout.");
        }
        // --- End of Bottom Navigation View Setup ---
    }


    private void setupDrawerContent(NavigationView navigationView) {
        navigationView.setNavigationItemSelectedListener(
                menuItem -> {
                    selectDrawerItem(menuItem);
                    return true;
                });
    }

    public void selectDrawerItem(MenuItem menuItem) {
        Intent intent = null;
        int itemId = menuItem.getItemId();

        // Standard navigation drawer items, matching HomeActivity's pattern
        if (itemId == R.id.nav_home) {
            intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        } else if (itemId == R.id.nav_tutorial) {
            intent = new Intent(this, TrainingActivity1.class);
        } else if (itemId == R.id.nav_halo_chat) {
            intent = new Intent(this, AIConvActivity.class);
        } else if (itemId == R.id.nav_add_score) {
            intent = new Intent(this, AddDataActivity.class);
        } else if (itemId == R.id.nav_add_habit) {
            // Current activity, close drawer or refresh
            Log.d(TAG, "Drawer: Add Habit selected (already here).");
        } else if (itemId == R.id.nav_reminders_pi) {
            intent = new Intent(this, RemindandPIActivity.class);
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }
        // ... add other drawer items from HomeActivity's drawer if needed ...

        if (intent != null) {
            try {
                startActivity(intent);
                // Finish AddHabitActivity if navigating to Home, otherwise user can navigate back
                if (itemId == R.id.nav_home) {
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }

        menuItem.setChecked(true); // Highlight the selected item
        // setTitle(menuItem.getTitle()); // Optionally set toolbar title
        drawerLayoutAddHabit.closeDrawers();
    }

    private void setDefaultSpinnerSelectionsForAddMode() {
        if (spinnerHabitViz != null && vizTypesArray != null && vizTypesArray.length > 0 && selectedVizType == null) {
            selectedVizType = vizTypesArray[0];
            spinnerHabitViz.setSelection(0);
        }
        if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty() && selectedIconName == null) {
            selectedIconName = availableIconNames.get(0);
            spinnerHabitIcon.setSelection(0);
            updateIconPreview(selectedIconName);
        }
    }

    private void loadHabitData(int habitId) {
        Habit habit = dbHelper.getHabitById(habitId);
        if (habit != null) {
            editTextHabitName.setText(habit.getName());
            editTextHabitDescription.setText(habit.getDescription());
            editTextHabitGoal.setText(habit.getGoal());

            if (spinnerHabitViz != null && vizTypesArray != null) {
                int vizPosition = Arrays.asList(vizTypesArray).indexOf(habit.getVizType());
                if (vizPosition >= 0) {
                    spinnerHabitViz.setSelection(vizPosition);
                    selectedVizType = habit.getVizType();
                } else {
                    Log.w(TAG, "Viz type from DB ('" + habit.getVizType() + "') not found. Defaulting.");
                    if (vizTypesArray.length > 0) {
                        spinnerHabitViz.setSelection(0);
                        selectedVizType = vizTypesArray[0];
                    }
                }
            }

            if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
                int iconPosition = availableIconNames.indexOf(habit.getImageResourceName());
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                    selectedIconName = habit.getImageResourceName();
                    updateIconPreview(selectedIconName);
                } else {
                    Log.w(TAG, "Icon name from DB ('" + habit.getImageResourceName() + "') not found. Defaulting.");
                    if (!availableIconNames.isEmpty()) {
                        spinnerHabitIcon.setSelection(0);
                        selectedIconName = availableIconNames.get(0);
                        updateIconPreview(selectedIconName);
                    }
                }
            }
        } else {
            Toast.makeText(this, "Error loading habit details.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Could not load habit with ID: " + habitId + ". Finishing activity.");
            finish();
        }
    }

    private void setupVizSpinner() {
        if (spinnerHabitViz == null) {
            Log.e(TAG, "setupVizSpinner: spinnerHabitViz is null. Cannot setup adapter.");
            return;
        }
        vizTypesArray = new String[]{"line", "bar"};
        ArrayAdapter<String> vizAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, vizTypesArray);
        vizAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitViz.setAdapter(vizAdapter);
        spinnerHabitViz.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedVizType = (String) parent.getItemAtPosition(position);
                Log.d(TAG, "Viz Type selected: " + selectedVizType);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (vizTypesArray != null && vizTypesArray.length > 0) {
                    selectedVizType = vizTypesArray[0];
                } else {
                    selectedVizType = null;
                }
            }
        });
    }

    private void setupIconSpinner() {
        if (spinnerHabitIcon == null) {
            Log.e(TAG, "setupIconSpinner: spinnerHabitIcon is null. Cannot setup adapter.");
            return;
        }
        availableIconNames = Arrays.asList("icon1", "icon2", "icon3", "icon4", "icon5", "icon6", "icon7");
        List<String> userFriendlyIconNames = new ArrayList<>();
        for (String iconName : availableIconNames) {
            String friendlyName = iconName.substring(0, 1).toUpperCase() + iconName.substring(1);
            if (iconName.matches("icon\\d+")) {
                friendlyName = "Icon " + iconName.substring(4);
            }
            userFriendlyIconNames.add(friendlyName);
        }
        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, userFriendlyIconNames);
        iconAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitIcon.setAdapter(iconAdapter);
        spinnerHabitIcon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedIconName = availableIconNames.get(position);
                Log.d(TAG, "Icon selected (actual name): " + selectedIconName);
                updateIconPreview(selectedIconName);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (availableIconNames != null && !availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                    updateIconPreview(selectedIconName);
                } else {
                    selectedIconName = null;
                }
            }
        });
    }

    private void updateIconPreview(String iconName) {
        if (imageViewIconPreview == null) {
            Log.w(TAG, "imageViewIconPreview is null in updateIconPreview");
            return;
        }
        if (iconName != null && !iconName.isEmpty()) {
            int imageResourceId = getResources().getIdentifier(iconName, "drawable", getPackageName());
            if (imageResourceId != 0) {
                imageViewIconPreview.setImageResource(imageResourceId);
                imageViewIconPreview.setVisibility(View.VISIBLE);
            } else {
                Log.w(TAG, "Drawable resource not found for preview: " + iconName);
                imageViewIconPreview.setImageResource(android.R.color.darker_gray);
                imageViewIconPreview.setVisibility(View.VISIBLE);
            }
        } else {
            imageViewIconPreview.setImageResource(android.R.color.transparent);
            imageViewIconPreview.setVisibility(View.GONE);
        }
    }

    private void saveOrUpdateHabit() {
        if (editTextHabitName == null || editTextHabitDescription == null || editTextHabitGoal == null ||
                spinnerHabitViz == null || spinnerHabitIcon == null) {
            Toast.makeText(this, "Error: UI components not initialized.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "saveOrUpdateHabit: One or more UI components are null.");
            return;
        }

        String name = editTextHabitName.getText().toString().trim();
        String description = editTextHabitDescription.getText().toString().trim();
        String goal = editTextHabitGoal.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editTextHabitName.setError("Name cannot be empty");
            Toast.makeText(this, "Please enter a habit name.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedVizType == null || selectedVizType.isEmpty()) {
            Toast.makeText(this, "Please select a visualization type.", Toast.LENGTH_SHORT).show();
            if (spinnerHabitViz.getAdapter() != null && spinnerHabitViz.getAdapter().getCount() > 0) {
                spinnerHabitViz.setSelection(0);
                selectedVizType = (String) spinnerHabitViz.getItemAtPosition(0);
                Log.w(TAG, "Defaulted viz type during save because it was null/empty.");
            } else {
                Log.e(TAG, "Cannot save, viz type is null and no defaults available from spinner.");
                return;
            }
        }

        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            if (spinnerHabitIcon.getAdapter() != null && spinnerHabitIcon.getAdapter().getCount() > 0 && availableIconNames != null && !availableIconNames.isEmpty()) {
                spinnerHabitIcon.setSelection(0);
                selectedIconName = availableIconNames.get(0); // Use the actual name from the list
                updateIconPreview(selectedIconName);
                Log.w(TAG, "Defaulted icon name during save because it was null/empty.");
            } else {
                Log.e(TAG, "Cannot save, icon name is null and no defaults available from spinner.");
                return;
            }
        }

        if (currentHabitId != -1) {
            Log.d(TAG, "Attempting to update habit ID: " + currentHabitId + ". Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            int rowsAffected = dbHelper.updateHabit(currentHabitId, name, selectedVizType, description, goal, selectedIconName);
            if (rowsAffected > 0) {
                Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK); // Indicate success for potential onActivityResult
                finish();
            } else {
                Toast.makeText(this, "Error updating habit.", Toast.LENGTH_LONG).show();
            }
        } else {
            Log.d(TAG, "Attempting to save new habit. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            long newRowId = dbHelper.insertHabit(name, selectedVizType, description, goal, selectedIconName);
            if (newRowId != -1) {
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK); // Indicate success for potential onActivityResult
                finish();
            } else {
                Toast.makeText(this, "Error saving habit.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayoutAddHabit.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAddHabit.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Pass the event to ActionBarDrawerToggle,
        // if it returns true, then it has handled the app icon touch event
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
