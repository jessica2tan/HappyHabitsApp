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
    private RadioGroup radioGroupIconColor;
    private ImageView imageViewIconPreview;
    private Button buttonSaveHabit;
    private Button buttonCancelAddHabit;

    // Database Helper
    private HabitDbHelper dbHelper;

    // Data for spinners and habit state
    private List<String> availableIconNames;
    private List<String> userFriendlyIconNames;
    private String selectedIconName = null;
    private String selectedIconColorHex = "#A2C394"; // Default to green

    // Map RadioButton IDs to their color hex values
    private Map<Integer, String> colorMap = new HashMap<>();

    // --- Intent Extras Constants ---
    public static final String EXTRA_IS_EDIT_MODE = "com.example.happyhabits.IS_EDIT_MODE";
    public static final String EXTRA_EDIT_HABIT_ID = "com.example.happyhabits.EDIT_HABIT_ID";
    // You might not need these if you always load by ID in edit mode
    public static final String EXTRA_EDIT_HABIT_NAME = "com.example.happyhabits.EDIT_HABIT_NAME";
    public static final String EXTRA_EDIT_HABIT_DESCRIPTION = "com.example.happyhabits.EDIT_HABIT_DESCRIPTION";
    public static final String EXTRA_EDIT_HABIT_TYPE = "com.example.happyhabits.EDIT_HABIT_TYPE";

    // ****** CORRECTED: currentHabitId is now long ******
    private long currentHabitId = -1L;
    private boolean isEditMode = false;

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
        Log.d(TAG, "onCreate: Activity started.");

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
                R.string.nav_open, // Ensure these strings are in your strings.xml
                R.string.nav_close // Ensure these strings are in your strings.xml
        );
        if (drawerToggle.getDrawerArrowDrawable() != null) {
            drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, android.R.color.white));
        }
        drawerLayoutAddHabit.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        setupDrawerContent(navigationViewAddHabit);

        // --- Initialize Habit Form Views ---
        editTextHabitName = findViewById(R.id.editTextHabitName);
        editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
        editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
        spinnerHabitIcon = findViewById(R.id.spinnerHabitIcon);
        radioGroupIconColor = findViewById(R.id.radioGroupIconColor);
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);

        // --- Initialize Spinners, RadioGroup ---
        initializeColorMap(); // Must be before setupColorRadioGroupListener and loadHabitDataForEditing
        // isEditMode is determined AFTER this, so setupIconSpinner needs to be aware or called again
        // setupIconSpinner(); // Moved after isEditMode determination
        setupColorRadioGroupListener(); // Sets listener, initial color selection if in add mode

        // --- Handle Intent for Edit Mode or Add Mode ---
        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra(EXTRA_IS_EDIT_MODE, false);
        // ****** CORRECTED: Get long extra for habit ID ******
        currentHabitId = intent.getLongExtra(EXTRA_EDIT_HABIT_ID, -1L);

        // Now that isEditMode is determined, setup icon spinner (it behaves differently for add/edit)
        setupIconSpinner();

        if (isEditMode) {
            if (currentHabitId != -1L) { // Check if a valid ID was actually passed for editing
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(R.string.title_edit_habit)); // Use string resource
                }
                buttonSaveHabit.setText(getString(R.string.update_habit_button_text)); // Use string resource
                Log.d(TAG, "onCreate: Edit mode for Habit ID: " + currentHabitId);
                loadHabitDataForEditing();
            } else {
                // This case means EXTRA_IS_EDIT_MODE was true, but no valid ID was provided.
                Log.e(TAG, "onCreate: Edit mode was requested, but an invalid Habit ID (-1L) was received. Defaulting to Add mode.");
                isEditMode = false; // Correct the mode
                setupForAddMode(); // Fallback to add mode
            }
        } else {
            // This handles both cases: EXTRA_IS_EDIT_MODE was false or not present.
            Log.d(TAG, "onCreate: Setup for Add mode (isEditMode=false or no valid ID received initially).");
            setupForAddMode();
        }

        // --- Button Click Listeners ---
        buttonSaveHabit.setOnClickListener(v -> saveOrUpdateHabit());
        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            setResult(RESULT_CANCELED);
            finish();
        });

        // --- Bottom Navigation View Setup ---
        bottomNavigationViewAddHabit = findViewById(R.id.bottom_navigation_add_habit);
        if (bottomNavigationViewAddHabit != null) {
            if (bottomNavigationViewAddHabit.getMenu().size() > 0) {
                bottomNavigationViewAddHabit.setSelectedItemId(R.id.navigation_add_habit);
            }
            bottomNavigationViewAddHabit.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    startActivityWithFlags(HomeActivity.class, Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    finish(); // Finish AddHabitActivity when going home
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    startActivityWithFlags(AddDataActivity.class, 0);
                    // Consider finishing this activity if you don't want it on the back stack
                    // finish();
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked (already here)");
                    return true;
                }
                return false;
            });
        }
    }

    private void setupForAddMode() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_add_new_habit)); // Use string resource
        }
        buttonSaveHabit.setText(getString(R.string.save_habit_button_text)); // Use string resource
        currentHabitId = -1L; // Ensure it's reset for add mode
        setDefaultSelectionsForAddMode();
    }

    private void loadHabitDataForEditing() {
        Log.d(TAG, "loadHabitDataForEditing: Loading data for Habit ID (long): " + currentHabitId);

        // Safety check BEFORE casting to int
        if (currentHabitId > Integer.MAX_VALUE || currentHabitId < Integer.MIN_VALUE) {
            Log.e(TAG, "CRITICAL: Habit ID " + currentHabitId + " is out of int range! Cannot safely cast. Aborting load.");
            Toast.makeText(this, "Error: Habit ID is too large to process.", Toast.LENGTH_LONG).show();
            // Fallback to add mode as a safety measure if the ID is too large for an int
            isEditMode = false; // Ensure we are not in edit mode anymore
            setupForAddMode();
            return; // Stop further processing for this edit attempt
        }

        // CASTING - USE WITH EXTREME CAUTION AND UNDERSTANDING OF RISKS
        int habitIdAsInt = (int) currentHabitId;
        Log.d(TAG, "loadHabitDataForEditing: Casting Habit ID to int: " + habitIdAsInt + " for DB query.");

        // Assuming dbHelper.getHabitById() expects an int
        Habit habitToEdit = dbHelper.getHabitById(habitIdAsInt);

        Log.d(TAG, "loadHabitDataForEditing: Fetched habitToEdit from DB for int ID " + habitIdAsInt + ": " + (habitToEdit != null ? habitToEdit.toString() : "null"));

        if (habitToEdit != null) {
            editTextHabitName.setText(habitToEdit.getName());
            editTextHabitDescription.setText(habitToEdit.getDescription());
            editTextHabitGoal.setText(habitToEdit.getGoal());

            selectedIconColorHex = habitToEdit.getIconColorHex();
            selectedIconName = habitToEdit.getImageResourceName();

            Log.d(TAG, "loadHabitDataForEditing: DB values - Name: " + habitToEdit.getName() +
                    ", Desc: " + habitToEdit.getDescription() + ", Goal: " + habitToEdit.getGoal() +
                    ", ColorHex: " + selectedIconColorHex + ", IconName: " + selectedIconName);

            // Set spinner for icon name
            if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty() && selectedIconName != null) {
                int iconPosition = availableIconNames.indexOf(selectedIconName);
                Log.d(TAG, "loadHabitDataForEditing: Trying to set spinner. selectedIconName: '" + selectedIconName + "', Found at position: " + iconPosition);
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                } else {
                    Log.w(TAG, "loadHabitDataForEditing: Loaded icon name '" + selectedIconName + "' not in spinner list. Defaulting spinner to pos 0.");
                    spinnerHabitIcon.setSelection(0); // Default to first item
                    if (!availableIconNames.isEmpty()) {
                        selectedIconName = availableIconNames.get(0); // Update selectedIconName to match spinner
                    }
                }
            } else {
                Log.w(TAG, "loadHabitDataForEditing: Skipping spinner set due to nulls or empty lists. Spinner: " + (spinnerHabitIcon != null) +
                        ", availableIconNames: " + (availableIconNames != null ? "size " + availableIconNames.size() : "null") +
                        ", selectedIconName: " + selectedIconName);
                // Consider setting a default icon if selectedIconName is null from DB or spinner setup fails
                if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
                    spinnerHabitIcon.setSelection(0);
                    selectedIconName = availableIconNames.get(0);
                }
            }

            // Set RadioButton for color
            boolean colorSetInRadioGroup = false;
            if (radioGroupIconColor != null && selectedIconColorHex != null && !selectedIconColorHex.isEmpty() && !colorMap.isEmpty()) {
                Log.d(TAG, "loadHabitDataForEditing: Trying to set color RadioButton. DB selectedIconColorHex: '" + selectedIconColorHex + "'");
                for (Map.Entry<Integer, String> entry : colorMap.entrySet()) {
                    // Case-insensitive comparison for hex color strings
                    if (selectedIconColorHex.equalsIgnoreCase(entry.getValue())) {
                        radioGroupIconColor.check(entry.getKey());
                        colorSetInRadioGroup = true;
                        Log.d(TAG, "loadHabitDataForEditing: Color match found! Setting RadioButton ID: " + entry.getKey() + " to checked for color " + entry.getValue());
                        break;
                    }
                }
            } else {
                Log.w(TAG, "loadHabitDataForEditing: Skipping RadioButton set due to nulls or empty map/colorHex. radioGroup: " + (radioGroupIconColor != null) + ", colorHex: " + selectedIconColorHex + ", colorMapEmpty: " + colorMap.isEmpty());
            }

            if (!colorSetInRadioGroup) {
                Log.w(TAG, "loadHabitDataForEditing: Loaded color '" + selectedIconColorHex + "' not found or could not be set in colorMap. Defaulting radio to Green.");
                Integer greenButtonId = R.id.radioColorGreen; // Make sure this ID exists in your layout and colorMap
                if (radioGroupIconColor != null && colorMap.containsKey(greenButtonId)) {
                    radioGroupIconColor.check(greenButtonId);
                    selectedIconColorHex = colorMap.get(greenButtonId); // Update color hex to match default
                    Log.d(TAG, "loadHabitDataForEditing: Defaulted color to Green. New hex: " + selectedIconColorHex);
                } else if (radioGroupIconColor != null && !colorMap.isEmpty()) {
                    // If green isn't an option, default to the first available color in the map
                    Map.Entry<Integer, String> firstColorEntry = colorMap.entrySet().iterator().next();
                    radioGroupIconColor.check(firstColorEntry.getKey());
                    selectedIconColorHex = firstColorEntry.getValue();
                    Log.w(TAG, "loadHabitDataForEditing: Green not available, defaulted to first color in map: " + selectedIconColorHex);
                } else {
                    Log.e(TAG, "loadHabitDataForEditing: Default Green RadioButton ID not in colorMap or colorMap is empty! Cannot set default color radio button.");
                    // selectedIconColorHex will retain its value from DB or become problematic if null
                }
            }
            updateIconPreview(selectedIconName); // Update preview with loaded (or defaulted) selections
        } else {
            // This case means the ID (after casting) didn't return a habit from the DB
            Log.e(TAG, "loadHabitDataForEditing: Failed to load habit data for (int) ID: " + habitIdAsInt + ". Habit object from DB is null.");
            Toast.makeText(this, "Error: Could not load habit details for editing.", Toast.LENGTH_LONG).show();
            // Fallback to add mode as a safety measure
            isEditMode = false; // Explicitly set out of edit mode
            setupForAddMode();
        }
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
        // Ensure these IDs correspond to RadioButton IDs in your layout
        colorMap.put(R.id.radioColorYellow, "#D9BC5F");
        colorMap.put(R.id.radioColorOrange, "#CE8964");
        colorMap.put(R.id.radioColorBlue, "#84A2A1");
        colorMap.put(R.id.radioColorGreen, "#A2C394");
        colorMap.put(R.id.radioColorPink, "#BEB0A8");
        Log.d(TAG, "initializeColorMap: Color map initialized with " + colorMap.size() + " colors.");

        // Set initial selectedIconColorHex based on a default RadioButton
        // This is primarily for "Add Mode". "Edit Mode" will override this in loadHabitDataForEditing.
        if (radioGroupIconColor != null) {
            int checkedRadioButtonId = radioGroupIconColor.getCheckedRadioButtonId();
            Integer defaultGreenId = R.id.radioColorGreen; // Make sure this ID is correct

            if (checkedRadioButtonId != -1 && colorMap.containsKey(checkedRadioButtonId)) {
                selectedIconColorHex = colorMap.get(checkedRadioButtonId);
                Log.d(TAG, "initializeColorMap: Initial color from initially checked RadioButton ID " + checkedRadioButtonId + ": " + selectedIconColorHex);
            } else if (colorMap.containsKey(defaultGreenId)){
                radioGroupIconColor.check(defaultGreenId);
                selectedIconColorHex = colorMap.get(defaultGreenId);
                Log.d(TAG, "initializeColorMap: No initial checked RadioButton or ID not in map. Defaulted to Green (ID: " + defaultGreenId + "): " + selectedIconColorHex);
            } else if (!colorMap.isEmpty()){
                // Fallback if Green is also missing (should not happen)
                Map.Entry<Integer, String> firstEntry = colorMap.entrySet().iterator().next();
                radioGroupIconColor.check(firstEntry.getKey());
                selectedIconColorHex = firstEntry.getValue();
                Log.w(TAG, "initializeColorMap: Default Green not found. Defaulted to first available color: " + selectedIconColorHex);
            } else {
                selectedIconColorHex = "#A2C394"; // Absolute fallback
                Log.e(TAG, "initializeColorMap: radioGroupIconColor or colorMap is problematic. Defaulted hex to Green.");
            }
        } else {
            selectedIconColorHex = "#A2C394"; // Fallback if radioGroupIconColor is null
            Log.w(TAG, "initializeColorMap: radioGroupIconColor was null. Defaulted selectedIconColorHex to Green: " + selectedIconColorHex);
        }
    }
    private void setupColorRadioGroupListener() {
        if (radioGroupIconColor == null) {
            Log.e(TAG, "setupColorRadioGroupListener: radioGroupIconColor is null. Cannot set listener.");
            return;
        }
        radioGroupIconColor.setOnCheckedChangeListener((group, checkedId) -> {
            if (colorMap.containsKey(checkedId)) {
                selectedIconColorHex = colorMap.get(checkedId);
                Log.d(TAG, "ColorRadioGroupListener: Color selected via RadioButton ID " + checkedId + ". New hex: " + selectedIconColorHex);
                updateIconPreview(selectedIconName); // Update preview when color changes
            } else {
                // This case should ideally not happen if all radio buttons in the group are in the map
                Log.w(TAG, "ColorRadioGroupListener: CheckedId " + checkedId + " not in colorMap. This is unexpected.");
                selectedIconColorHex = "#A2C394"; // Fallback to a default color (e.g., green)
                updateIconPreview(selectedIconName);
            }
        });
        Log.d(TAG, "setupColorRadioGroupListener: Listener set.");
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
            // No new intent needed, just close drawer
        } else if (itemId == R.id.nav_reminders_pi) {
            intent = new Intent(this, RemindandPIActivity.class);
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }
        // Add other cases as needed

        if (intent != null) {
            try {
                startActivity(intent);
                if (itemId == R.id.nav_home) { // Finish this activity if navigating to home
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }
        menuItem.setChecked(true); // Highlight the selected item
        if (drawerLayoutAddHabit != null) {
            drawerLayoutAddHabit.closeDrawers();
        }
    }

    private void setDefaultSelectionsForAddMode() {
        Log.d(TAG, "setDefaultSelectionsForAddMode: Setting defaults for new habit.");
        editTextHabitName.setText("");
        editTextHabitDescription.setText("");
        editTextHabitGoal.setText("");

        if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
            spinnerHabitIcon.setSelection(0);
            selectedIconName = availableIconNames.get(0);
            Log.d(TAG, "setDefaultSelectionsForAddMode: Default icon set to: " + selectedIconName);
        } else {
            selectedIconName = null; // Should have a fallback icon drawable name
            Log.w(TAG, "setDefaultSelectionsForAddMode: No icons available for default selection.");
        }

        // Default color selection for add mode
        // `initializeColorMap` already handles setting a default checked radio button (green)
        // and updating `selectedIconColorHex`. So, we just ensure `selectedIconColorHex` reflects that.
        if (radioGroupIconColor != null && colorMap.containsKey(radioGroupIconColor.getCheckedRadioButtonId())) {
            selectedIconColorHex = colorMap.get(radioGroupIconColor.getCheckedRadioButtonId());
        } else if (!colorMap.isEmpty()) {
            // Fallback if the default checked one isn't in map (should not happen with R.id.radioColorGreen)
            radioGroupIconColor.check(R.id.radioColorGreen); // Explicitly check Green
            selectedIconColorHex = colorMap.get(R.id.radioColorGreen);
        } else {
            selectedIconColorHex = "#A2C394"; // Absolute fallback
        }
        Log.d(TAG, "setDefaultSelectionsForAddMode: Default color hex: " + selectedIconColorHex);

        updateIconPreview(selectedIconName);
    }

    private void setupIconSpinner() {
        if (spinnerHabitIcon == null) {
            Log.e(TAG, "setupIconSpinner: spinnerHabitIcon is null. Cannot proceed.");
            return;
        }
        availableIconNames = Arrays.asList(
                "icn_happy_face", "icn_study_books", "icn_water",
                "icon1", "icon2", "icon3", "icon4"  // Make sure these drawables exist
        );
        userFriendlyIconNames = Arrays.asList(
                "Happy Face", "Study Books", "Water Drop",
                "Icon One", "Icon Two", "Icon Three", "Icon Four"
        );

        if (availableIconNames.size() != userFriendlyIconNames.size()) {
            Log.e(TAG, "setupIconSpinner: Icon name lists size mismatch! available: " + availableIconNames.size() + ", userFriendly: " + userFriendlyIconNames.size());
            Toast.makeText(this, "Error: Icon setup mismatch.", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "setupIconSpinner: Setting up adapter with " + userFriendlyIconNames.size() + " icons.");

        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, userFriendlyIconNames);
        iconAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitIcon.setAdapter(iconAdapter);

        spinnerHabitIcon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < availableIconNames.size()) {
                    selectedIconName = availableIconNames.get(position);
                    Log.d(TAG, "IconSpinnerListener: Icon selected via spinner - User: '" + userFriendlyIconNames.get(position) + "', Actual: '" + selectedIconName + "' at pos " + position);
                    updateIconPreview(selectedIconName);
                } else {
                    Log.w(TAG, "IconSpinnerListener: Invalid position " + position + " for availableIconNames size " + availableIconNames.size());
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Default to first icon if available, or handle as needed
                if (availableIconNames != null && !availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                    Log.d(TAG, "IconSpinnerListener: Nothing selected, defaulting to first icon: " + selectedIconName);
                } else {
                    selectedIconName = null; // Or a specific default placeholder name
                    Log.w(TAG, "IconSpinnerListener: Nothing selected and no icons available to default to.");
                }
                updateIconPreview(selectedIconName);
            }
        });

        // Initial selection for add mode (edit mode handles its selection in loadHabitDataForEditing)
        if (!isEditMode && availableIconNames != null && !availableIconNames.isEmpty()) {
            selectedIconName = availableIconNames.get(0); // Default to first icon
            spinnerHabitIcon.setSelection(0); // Ensure spinner UI matches
            Log.d(TAG, "setupIconSpinner: Add mode - Initial icon selected: " + selectedIconName);
        }
    }

    private void updateIconPreview(String iconName) {
        if (imageViewIconPreview == null) {
            Log.e(TAG, "updateIconPreview: imageViewIconPreview is null.");
            return;
        }
        if (iconName != null && !iconName.isEmpty()) {
            int imageResourceId = getResources().getIdentifier(iconName, "drawable", getPackageName());
            Log.d(TAG, "updateIconPreview: Updating preview for iconName: '" + iconName + "', colorHex: '" + selectedIconColorHex + "'. Resource ID: " + imageResourceId);
            if (imageResourceId != 0) {
                Drawable iconDrawable = ContextCompat.getDrawable(this, imageResourceId);
                if (iconDrawable != null) {
                    Drawable mutableDrawable = DrawableCompat.wrap(iconDrawable.mutate());
                    if (selectedIconColorHex != null && !selectedIconColorHex.isEmpty()) {
                        try {
                            DrawableCompat.setTintMode(mutableDrawable, PorterDuff.Mode.SRC_IN);
                            DrawableCompat.setTint(mutableDrawable, Color.parseColor(selectedIconColorHex));
                        } catch (IllegalArgumentException e) {
                            Log.e(TAG, "updateIconPreview: Invalid color hex for tint: '" + selectedIconColorHex + "'", e);
                            // Optionally, clear tint or use a default if parse fails
                            // DrawableCompat.setTintList(mutableDrawable, null); // Clear tint
                        }
                    } else {
                        Log.w(TAG, "updateIconPreview: selectedIconColorHex is null or empty, not tinting.");
                        DrawableCompat.setTintList(mutableDrawable, null); // Ensure no old tint remains
                    }
                    imageViewIconPreview.setImageDrawable(mutableDrawable);
                    imageViewIconPreview.setVisibility(View.VISIBLE);
                } else {
                    Log.w(TAG, "updateIconPreview: Drawable for resource ID " + imageResourceId + " (iconName: '" + iconName + "') is null.");
                    imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Placeholder
                }
            } else {
                Log.w(TAG, "updateIconPreview: Icon resource ID not found for iconName: '" + iconName + "'. Setting placeholder.");
                imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Placeholder for missing resource
            }
        } else {
            Log.d(TAG, "updateIconPreview: iconName is null or empty. Hiding preview.");
            imageViewIconPreview.setVisibility(View.GONE);
        }
    }

    private void saveOrUpdateHabit() {
        String name = editTextHabitName.getText().toString().trim();
        String description = editTextHabitDescription.getText().toString().trim();
        String goal = editTextHabitGoal.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editTextHabitName.setError("Name cannot be empty");
            Toast.makeText(this, "Please enter a habit name.", Toast.LENGTH_SHORT).show();
            return;
        }
        editTextHabitName.setError(null); // Clear error if any

        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            // Potentially highlight the spinner or show an error near it
            return;
        }

        // Color should always be selected/defaulted. selectedIconColorHex is updated by radio group listener or defaults.
        if (selectedIconColorHex == null || selectedIconColorHex.isEmpty()) {
            Log.w(TAG, "saveOrUpdateHabit: selectedIconColorHex is null or empty at save time. This is unexpected. Defaulting to Green.");
            // Attempt to re-sync with a default radio button or set a hardcoded default
            if (radioGroupIconColor != null && !colorMap.isEmpty() && colorMap.containsKey(R.id.radioColorGreen)) {
                radioGroupIconColor.check(R.id.radioColorGreen); // Check green
                selectedIconColorHex = colorMap.get(R.id.radioColorGreen); // Get its color
            } else {
                selectedIconColorHex = "#A2C394"; // Fallback default Green
            }
        }
        Log.d(TAG, "saveOrUpdateHabit: Proceeding with save/update. Name: '" + name + "', Color: '" + selectedIconColorHex + "', Icon: '" + selectedIconName + "', Goal: '" + goal + "'");

        if (isEditMode && currentHabitId != -1L) { // Check against -1L for long
            Log.d(TAG, "saveOrUpdateHabit: Updating habit ID (long): " + currentHabitId);

            // Safety check BEFORE casting to int
            if (currentHabitId > Integer.MAX_VALUE || currentHabitId < Integer.MIN_VALUE) {
                Log.e(TAG, "CRITICAL: Habit ID " + currentHabitId + " is out of int range for update! Cannot safely cast.");
                Toast.makeText(this, "Error: Habit ID is too large to update.", Toast.LENGTH_LONG).show();
                return; // Prevent update if ID is too large
            }

            // CASTING - USE WITH EXTREME CAUTION
            int habitIdAsInt = (int) currentHabitId;
            Log.d(TAG, "saveOrUpdateHabit: Casting Habit ID to int: " + habitIdAsInt + " for DB update.");

            // Pass the CASTED int value
            int rowsAffected = dbHelper.updateHabit(habitIdAsInt, name, selectedIconColorHex, description, goal, selectedIconName);

            if (rowsAffected > 0) {
                Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error updating habit. No changes made or DB error.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "saveOrUpdateHabit: Update failed for ID (int) " + habitIdAsInt + ". Rows affected: " + rowsAffected);
            }
        } else {
            // ... (code for inserting new habit - this part uses dbHelper.insertHabit which returns long, so likely okay) ...
            Log.d(TAG, "saveOrUpdateHabit: Saving new habit.");
            long newRowId = dbHelper.insertHabit(name, selectedIconColorHex, description, goal, selectedIconName);
            if (newRowId != -1L) { // Check against -1L for long
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error saving habit.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "saveOrUpdateHabit: Insert failed. New Row ID: " + newRowId);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
        Log.d(TAG, "onDestroy called.");
    }

    @Override
    public void onBackPressed() {
        if (drawerLayoutAddHabit != null && drawerLayoutAddHabit.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAddHabit.closeDrawer(GravityCompat.START);
        } else {
            Log.d(TAG, "onBackPressed: No drawer open, or activity finishing. Setting result to CANCELED.");
            setResult(RESULT_CANCELED); // User pressed back, treat as cancel if not handled by drawer
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Pass the event to ActionBarDrawerToggle, if it returns true, then it has handled the app icon touch event
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
