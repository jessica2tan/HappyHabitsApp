package com.example.happyhabits;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AddHabitActivity extends AppCompatActivity {

    private static final String TAG = "AddHabitActivity";

    // Views for habit form
    private EditText editTextHabitName;
    private EditText editTextHabitDescription;
    private EditText editTextHabitGoal;
    private Spinner spinnerHabitIcon;
    private RadioGroup radioGroupIconColor; // Added
    private ImageView imageViewIconPreview;
    private Button buttonSaveHabit;
    private Button buttonCancelAddHabit;

    // Database Helper
    private HabitDbHelper dbHelper;

    // Data for spinners and habit state
    private List<String> availableIconNames;
    private String selectedIconName = null;
    private String selectedIconColorHex = "#A2C394"; // Default to green, matching XML if needed

    // Map RadioButton IDs to their color hex values for easier lookup
    private Map<Integer, String> colorMap = new HashMap<>();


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
        // Ensure the drawer toggle color is visible on the toolbar
        // If your toolbar is dark, use a light color like white. If light, use a dark color.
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
        radioGroupIconColor = findViewById(R.id.radioGroupIconColor); // Added
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);

        // --- Initialize Spinners, RadioGroup, and Load Data ---
        initializeColorMap(); // Initialize the color map
        setupIconSpinner();
        setupColorRadioGroupListener(); // Setup listener for RadioGroup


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
                setDefaultSelectionsForAddMode();
            }
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add New Habit");
            buttonSaveHabit.setText("Save Habit");
            Log.d(TAG, "Add mode (no ID received).");
            setDefaultSelectionsForAddMode();
        }
        // --- End of Spinner, RadioGroup, and Data Loading ---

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
            if (bottomNavigationViewAddHabit.getMenu().size() > 0) {
                bottomNavigationViewAddHabit.setSelectedItemId(R.id.navigation_add_habit);
            } else {
                Log.w(TAG, "onCreate: BottomNavigationView menu is empty. Check app:menu attribute.");
            }
            bottomNavigationViewAddHabit.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    startActivityWithFlags(HomeActivity.class, Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    startActivityWithFlags(AddDataActivity.class, 0); // Or specific flags if needed
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked (already here)");
                    return true;
                }
                return false;
            });
        } else {
            Log.w(TAG, "onCreate: bottomNavigationViewAddHabit NOT FOUND.");
        }
        // --- End of Bottom Navigation View Setup ---
    }

    private void startActivityWithFlags(Class<?> activityClass, int flags) {
        try {
            Intent intent = new Intent(AddHabitActivity.this, activityClass);
            if (flags != 0) {
                intent.addFlags(flags);
            }
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to start " + activityClass.getSimpleName() + " from BottomNav", e);
            Toast.makeText(AddHabitActivity.this, "Error opening page.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeColorMap() {
        // Storing the actual hex values from your colors.xml
        // Ensure these IDs match the RadioButton IDs in your XML
        colorMap.put(R.id.radioColorYellow, "#D9BC5F");
        colorMap.put(R.id.radioColorOrange, "#CE8964");
        colorMap.put(R.id.radioColorBlue, "#84A2A1");
        colorMap.put(R.id.radioColorGreen, "#A2C394");
        colorMap.put(R.id.radioColorPink, "#BEB0A8");

        // Set default selected color based on the initially checked RadioButton in XML (if any)
        int checkedRadioButtonId = radioGroupIconColor.getCheckedRadioButtonId();
        if (colorMap.containsKey(checkedRadioButtonId)) {
            selectedIconColorHex = colorMap.get(checkedRadioButtonId);
        } else if (!colorMap.isEmpty()) {
            // Fallback if no radio button is checked in XML, check the first one programmatically
            Integer firstColorButtonId = colorMap.keySet().iterator().next();
            radioGroupIconColor.check(firstColorButtonId);
            selectedIconColorHex = colorMap.get(firstColorButtonId);
        }
        Log.d(TAG, "Initial selectedIconColorHex: " + selectedIconColorHex);
    }

    private void setupColorRadioGroupListener() {
        if (radioGroupIconColor == null) {
            Log.e(TAG, "radioGroupIconColor is null. Cannot set listener.");
            return;
        }
        radioGroupIconColor.setOnCheckedChangeListener((group, checkedId) -> {
            if (colorMap.containsKey(checkedId)) {
                selectedIconColorHex = colorMap.get(checkedId);
                Log.d(TAG, "Color selected: " + selectedIconColorHex);
                updateIconPreview(selectedIconName); // Update preview to reflect color change
            } else {
                Log.w(TAG, "CheckedId " + checkedId + " not in colorMap.");
                // Fallback to a default if a radio button without a map entry is somehow checked
                selectedIconColorHex = "#CCCCCC"; // A generic default
            }
        });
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
            Log.d(TAG, "Drawer: Add Habit selected (already here).");
        } else if (itemId == R.id.nav_reminders_pi) {
            intent = new Intent(this, RemindandPIActivity.class);
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }

        if (intent != null) {
            try {
                startActivity(intent);
                if (itemId == R.id.nav_home) {
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }

        menuItem.setChecked(true);
        drawerLayoutAddHabit.closeDrawers();
    }

    private void setDefaultSelectionsForAddMode() {
        // Spinner default
        if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty() && selectedIconName == null) {
            selectedIconName = availableIconNames.get(0);
            spinnerHabitIcon.setSelection(0);
            // updateIconPreview will be called by spinner's onItemSelected or explicitly after color set
        }

        // RadioGroup default color (set one checked if none are by default in XML, or ensure selectedIconColorHex is initialized)
        if (radioGroupIconColor.getCheckedRadioButtonId() == -1 && !colorMap.isEmpty()) {
            // Check the green one by default if nothing else is set
            radioGroupIconColor.check(R.id.radioColorGreen); // Assuming R.id.radioColorGreen exists
            selectedIconColorHex = colorMap.get(R.id.radioColorGreen);
        } else if (radioGroupIconColor.getCheckedRadioButtonId() != -1){
            selectedIconColorHex = colorMap.get(radioGroupIconColor.getCheckedRadioButtonId());
        } else {
            selectedIconColorHex = "#A2C394"; // Fallback default color hex
        }
        Log.d(TAG, "setDefaultSelectionsForAddMode - Selected Color: " + selectedIconColorHex + ", Icon: " + selectedIconName);
        updateIconPreview(selectedIconName); // Initial preview update
    }

    private void loadHabitData(int habitId) {
        Habit habit = dbHelper.getHabitById(habitId);
        if (habit != null) {
            editTextHabitName.setText(habit.getName());
            editTextHabitDescription.setText(habit.getDescription());
            editTextHabitGoal.setText(habit.getGoal());
            selectedIconColorHex = habit.getIconColorHex(); // Assuming Habit model has getIconColor()

            // Set spinner for icon name
            if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
                int iconPosition = availableIconNames.indexOf(habit.getImageResourceName());
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                    selectedIconName = habit.getImageResourceName();
                } else {
                    Log.w(TAG, "Icon name from DB ('" + habit.getImageResourceName() + "') not found. Defaulting spinner.");
                    if (!availableIconNames.isEmpty()) {
                        spinnerHabitIcon.setSelection(0);
                        selectedIconName = availableIconNames.get(0);
                    }
                }
            }

            // Set RadioButton for color
            boolean colorSet = false;
            if (selectedIconColorHex != null && !selectedIconColorHex.isEmpty()) {
                for (Map.Entry<Integer, String> entry : colorMap.entrySet()) {
                    if (Objects.equals(selectedIconColorHex.toUpperCase(), entry.getValue().toUpperCase())) {
                        radioGroupIconColor.check(entry.getKey());
                        colorSet = true;
                        Log.d(TAG, "Loaded habit color " + selectedIconColorHex + " and set RadioButton ID: " + entry.getKey());
                        break;
                    }
                }
            }
            if (!colorSet) {
                Log.w(TAG, "Habit color '" + selectedIconColorHex + "' from DB not found in colorMap. Defaulting RadioButton.");
                // Default to the first radio button or a specific one if color doesn't match
                if (!colorMap.isEmpty()) {
                    radioGroupIconColor.check(R.id.radioColorGreen); // Default to green
                    selectedIconColorHex = colorMap.get(R.id.radioColorGreen); // Update selected color
                }
            }
            updateIconPreview(selectedIconName); // Update preview with loaded data
        } else {
            Toast.makeText(this, "Error loading habit details.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Could not load habit with ID: " + habitId + ". Finishing activity.");
            finish();
        }
    }

    private void setupIconSpinner() {
        if (spinnerHabitIcon == null) {
            Log.e(TAG, "setupIconSpinner: spinnerHabitIcon is null.");
            return;
        }
        // Icon names WITHOUT extension
        availableIconNames = Arrays.asList(
                "icn_happy_face",
                "icn_study_books",
                "icn_water",
                "icon1",
                "icon2",
                "icon3",
                "icon4"
        );

        // User friendly app names
        List<String> userFriendlyIconNames = Arrays.asList(
                "Happy Face",
                "Study Books",
                "Water Drop",
                "Icon One",
                "Icon Two",
                "Icon Three",
                "Icon Four"
        );
        if (availableIconNames.size() != userFriendlyIconNames.size()) {
            Log.e(TAG, "Mismatch between available icon names and user-friendly names. Check lists.");
            Toast.makeText(this, "Error setting up icon names.", Toast.LENGTH_LONG).show();
            return;
        }


        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, userFriendlyIconNames); // Use the new list
        iconAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitIcon.setAdapter(iconAdapter);

        spinnerHabitIcon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedIconName = availableIconNames.get(position);
                Log.d(TAG, "Icon selected (user-friendly: " + userFriendlyIconNames.get(position) + ", actual name: " + selectedIconName + ")");
                updateIconPreview(selectedIconName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (availableIconNames != null && !availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                } else {
                    selectedIconName = null;
                }
                updateIconPreview(selectedIconName);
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
                Drawable iconDrawable = ContextCompat.getDrawable(this, imageResourceId);
                if (iconDrawable != null) {
                    // Apply color tint
                    if (selectedIconColorHex != null && !selectedIconColorHex.isEmpty()) {
                        try {
                            // Create a mutable copy for tinting
                            Drawable mutableDrawable = DrawableCompat.wrap(iconDrawable.mutate());
                            DrawableCompat.setTintMode(mutableDrawable, PorterDuff.Mode.SRC_IN);
                            DrawableCompat.setTint(mutableDrawable, Color.parseColor(selectedIconColorHex));
                            imageViewIconPreview.setImageDrawable(mutableDrawable);
                        } catch (IllegalArgumentException e) {
                            Log.e(TAG, "Invalid color hex for tinting: " + selectedIconColorHex, e);
                            imageViewIconPreview.setImageDrawable(iconDrawable); // Show original if color is bad
                        }
                    } else {
                        imageViewIconPreview.setImageDrawable(iconDrawable); // No color selected, show original
                    }
                    imageViewIconPreview.setVisibility(View.VISIBLE);
                } else {
                    Log.w(TAG, "Drawable resource loaded as null for: " + iconName);
                    imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Placeholder
                    imageViewIconPreview.setVisibility(View.VISIBLE);
                }
            } else {
                Log.w(TAG, "Drawable resource ID not found for preview: " + iconName);
                imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Placeholder
                imageViewIconPreview.setVisibility(View.VISIBLE);
            }
        } else {
            imageViewIconPreview.setImageResource(android.R.color.transparent);
            imageViewIconPreview.setVisibility(View.GONE);
        }
    }


    private void saveOrUpdateHabit() {
        // Basic validation for UI components
        if (editTextHabitName == null || editTextHabitDescription == null || editTextHabitGoal == null ||
                spinnerHabitIcon == null || radioGroupIconColor == null) {
            Toast.makeText(this, "Error: UI components not initialized.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "saveOrUpdateHabit: One or more UI components are null.");
            return;
        }

        String name = editTextHabitName.getText().toString().trim();
        String description = editTextHabitDescription.getText().toString().trim();
        String goal = editTextHabitGoal.getText().toString().trim(); // Goal is optional, so empty is fine

        // Validate Habit Name
        if (TextUtils.isEmpty(name)) {
            editTextHabitName.setError("Name cannot be empty");
            Toast.makeText(this, "Please enter a habit name.", Toast.LENGTH_SHORT).show();
            return;
        }
        editTextHabitName.setError(null); // Clear error if any

        // Validate Icon Selection
        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon shape.", Toast.LENGTH_SHORT).show();
            // Optionally, try to set a default if spinner has items
            if (spinnerHabitIcon.getAdapter() != null && spinnerHabitIcon.getAdapter().getCount() > 0 &&
                    availableIconNames != null && !availableIconNames.isEmpty()) {
                spinnerHabitIcon.setSelection(0);
                selectedIconName = availableIconNames.get(0);
                updateIconPreview(selectedIconName); // Also updates with current color
            } else {
                Log.e(TAG, "Cannot save, icon name is null and no defaults available.");
                return;
            }
        }

        // Color should always be selected due to RadioGroup behavior and defaults
        // If selectedIconColorHex is somehow null, assign a default.
        if (selectedIconColorHex == null || selectedIconColorHex.isEmpty()) {
            Log.w(TAG, "selectedIconColorHex was null/empty during save. Defaulting to #CCCCCC.");
            selectedIconColorHex = "#CCCCCC"; // A safe default color
            // Attempt to re-check a default radio button if needed
            if (!colorMap.isEmpty()) {
                radioGroupIconColor.check(R.id.radioColorGreen); // Or your preferred default
                selectedIconColorHex = colorMap.get(R.id.radioColorGreen);
            }
        }


        // Proceed with saving or updating
        if (currentHabitId != -1) {
            // Update existing habit
            Log.d(TAG, "Attempting to update habit ID: " + currentHabitId +
                    ". Name: " + name +
                    ", Color: " + selectedIconColorHex +
                    ", Icon: " + selectedIconName);
            int rowsAffected = dbHelper.updateHabit(currentHabitId, name, selectedIconColorHex, description, goal, selectedIconName);
            if (rowsAffected > 0) {
                Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error updating habit.", Toast.LENGTH_LONG).show();
            }
        } else {
            // Insert new habit
            Log.d(TAG, "Attempting to save new habit. Name: " + name +
                    ", Color: " + selectedIconColorHex +
                    ", Icon: " + selectedIconName);
            long newRowId = dbHelper.insertHabit(name, selectedIconColorHex, description, goal, selectedIconName);
            if (newRowId != -1) {
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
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
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
