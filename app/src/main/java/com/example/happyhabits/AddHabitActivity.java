/*
                                 HAPPY HABITS!!
                                ================
by Jessica Tan and Stephen Newcomb
July 29th, 2025
CSCI 5211
PLEASE NOTE: This app was created on Android Studio Narwhal | 2025.1.1 Patch 1
             We've noticed you're running Meerkat, and this app may not run on
             older versions of Android Studio

 */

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

import androidx.activity.OnBackPressedCallback;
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
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AddHabitActivity extends AppCompatActivity {

    private static final String TAG = "AddHabitActivity";

    private EditText editTextHabitName;
    private EditText editTextHabitDescription;
    private EditText editTextHabitGoal;
    private Spinner spinnerHabitIcon;
    private RadioGroup radioGroupIconColor;
    private ImageView imageViewIconPreview;
    private Button buttonSaveHabit;
    private Button buttonCancelAddHabit;

    private HabitDbHelper dbHelper;

    private List<String> availableIconNames;
    private List<String> userFriendlyIconNames;
    private String selectedIconName = null;
    private String selectedIconColorHex = "#A2C394";

    private Map<Integer, String> colorMap = new HashMap<>();

    public static final String EXTRA_IS_EDIT_MODE = "com.example.happyhabits.IS_EDIT_MODE";
    public static final String EXTRA_EDIT_HABIT_ID = "com.example.happyhabits.EDIT_HABIT_ID";
    public static final String EXTRA_EDIT_HABIT_NAME = "com.example.happyhabits.EDIT_HABIT_NAME";
    public static final String EXTRA_EDIT_HABIT_DESCRIPTION = "com.example.happyhabits.EDIT_HABIT_DESCRIPTION";
    public static final String EXTRA_EDIT_HABIT_TYPE = "com.example.happyhabits.EDIT_HABIT_TYPE";

    private long currentHabitId = -1L;
    private boolean isEditMode = false;

    private DrawerLayout drawerLayoutAddHabit;
    private NavigationView navigationViewAddHabit;
    private Toolbar toolbarAddHabit;
    private ActionBarDrawerToggle drawerToggle;

    private BottomAppBar bottomAppBarAddHabit;
    private BottomNavigationView bottomNavViewInBarAddHabit;
    private FloatingActionButton fabAddHabitPage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);
        Log.d(TAG, "onCreate: Activity started.");

        dbHelper = new HabitDbHelper(this);

        toolbarAddHabit = findViewById(R.id.toolbar_add_habit);
        setSupportActionBar(toolbarAddHabit);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setHomeButtonEnabled(false);
        }


        drawerLayoutAddHabit = findViewById(R.id.drawer_layout_add_habit);
        navigationViewAddHabit = findViewById(R.id.nav_view_add_habit);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutAddHabit,
                toolbarAddHabit,
                R.string.nav_open,
                R.string.nav_close
        );
        if (drawerToggle.getDrawerArrowDrawable() != null) {
            drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
        }
        drawerLayoutAddHabit.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        setupDrawerContent(navigationViewAddHabit);

        editTextHabitName = findViewById(R.id.editTextHabitName);
        editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
        editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
        spinnerHabitIcon = findViewById(R.id.spinnerHabitIcon);
        radioGroupIconColor = findViewById(R.id.radioGroupIconColor);
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);

        initializeColorMap();
        setupColorRadioGroupListener();

        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra(EXTRA_IS_EDIT_MODE, false);
        currentHabitId = intent.getLongExtra(EXTRA_EDIT_HABIT_ID, -1L);

        setupIconSpinner();

        if (isEditMode) {
            if (currentHabitId != -1L) {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(R.string.title_edit_habit));
                }
                buttonSaveHabit.setText(getString(R.string.update_habit_button_text));
                Log.d(TAG, "onCreate: Edit mode for Habit ID: " + currentHabitId);
                loadHabitDataForEditing();
            } else {
                Log.e(TAG, "onCreate: Edit mode was requested, but an invalid Habit ID (-1L) was received. Defaulting to Add mode.");
                isEditMode = false;
                setupForAddMode();
            }
        } else {
            Log.d(TAG, "onCreate: Setup for Add mode.");
            setupForAddMode();
        }

        buttonSaveHabit.setOnClickListener(v -> saveOrUpdateHabit());
        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            setResult(RESULT_CANCELED);
            finish();
        });

        bottomAppBarAddHabit = findViewById(R.id.bottom_app_bar_add_habit);
        bottomNavViewInBarAddHabit = findViewById(R.id.bottom_navigation_view_in_bar_add_habit);
        fabAddHabitPage = findViewById(R.id.fab_add_habit_page);

        if (fabAddHabitPage != null) {
            fabAddHabitPage.setOnClickListener(v -> {
                Log.d(TAG, "FAB (fab_add_habit_page) clicked - intended for Home");
                startActivityWithFlags(HomeActivity.class, Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                finish();
            });
        }

        if (bottomNavViewInBarAddHabit != null) {
            Log.d(TAG, "onCreate: bottomNavViewInBarAddHabit FOUND.");
            bottomNavViewInBarAddHabit.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    Log.d(TAG, "BottomNav: Home clicked");
                    startActivityWithFlags(HomeActivity.class, Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_record_data) {
                    Log.d(TAG, "BottomNav: Record Data clicked");
                    startActivityWithFlags(AddDataActivity.class, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    Log.d(TAG, "BottomNav: Add Habit clicked (already here)");
                    return true;
                }
                return false;
            });
            if (bottomNavViewInBarAddHabit.getMenu().findItem(R.id.navigation_add_habit) != null) {
                bottomNavViewInBarAddHabit.setSelectedItemId(R.id.navigation_add_habit);
            }
        } else {
            Log.w(TAG, "onCreate: bottomNavViewInBarAddHabit NOT FOUND.");
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutAddHabit != null && drawerLayoutAddHabit.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutAddHabit.closeDrawer(GravityCompat.START);
                } else {
                    Log.d(TAG, "onBackPressed: No drawer open, or activity finishing. Setting result to CANCELED.");
                    setResult(RESULT_CANCELED);
                    if (isTaskRoot() && getSupportFragmentManager().getBackStackEntryCount() == 0) {
                        finishAffinity();
                    } else {
                        finish();
                    }
                }
            }
        });
    }

    private void setupForAddMode() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.title_add_new_habit));
        }
        buttonSaveHabit.setText(getString(R.string.save_habit_button_text));
        currentHabitId = -1L;
        setDefaultSelectionsForAddMode();
    }

    private void loadHabitDataForEditing() {
        Log.d(TAG, "loadHabitDataForEditing: Loading data for Habit ID (long): " + currentHabitId);
        if (currentHabitId > Integer.MAX_VALUE || currentHabitId < Integer.MIN_VALUE) {
            Log.e(TAG, "CRITICAL: Habit ID " + currentHabitId + " is out of int range! Cannot safely cast. Aborting load.");
            Toast.makeText(this, "Error: Habit ID is too large to process.", Toast.LENGTH_LONG).show();
            isEditMode = false;
            setupForAddMode();
            return;
        }
        int habitIdAsInt = (int) currentHabitId;
        Log.d(TAG, "loadHabitDataForEditing: Casting Habit ID to int: " + habitIdAsInt + " for DB query.");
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

            if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty() && selectedIconName != null) {
                int iconPosition = availableIconNames.indexOf(selectedIconName);
                Log.d(TAG, "loadHabitDataForEditing: Trying to set spinner. selectedIconName: '" + selectedIconName + "', Found at position: " + iconPosition);
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                } else {
                    Log.w(TAG, "loadHabitDataForEditing: Loaded icon name '" + selectedIconName + "' not in spinner list. Defaulting spinner to pos 0.");
                    spinnerHabitIcon.setSelection(0);
                    if (!availableIconNames.isEmpty()) {
                        selectedIconName = availableIconNames.get(0);
                    }
                }
            } else {
                Log.w(TAG, "loadHabitDataForEditing: Skipping spinner set due to nulls or empty lists.");
                if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
                    spinnerHabitIcon.setSelection(0);
                    selectedIconName = availableIconNames.get(0);
                }
            }

            boolean colorSetInRadioGroup = false;
            if (radioGroupIconColor != null && selectedIconColorHex != null && !selectedIconColorHex.isEmpty() && !colorMap.isEmpty()) {
                Log.d(TAG, "loadHabitDataForEditing: Trying to set color RadioButton. DB selectedIconColorHex: '" + selectedIconColorHex + "'");
                for (Map.Entry<Integer, String> entry : colorMap.entrySet()) {
                    if (selectedIconColorHex.equalsIgnoreCase(entry.getValue())) {
                        radioGroupIconColor.check(entry.getKey());
                        colorSetInRadioGroup = true;
                        Log.d(TAG, "loadHabitDataForEditing: Color match found! Setting RadioButton ID: " + entry.getKey() + " to checked for color " + entry.getValue());
                        break;
                    }
                }
            } else {
                Log.w(TAG, "loadHabitDataForEditing: Skipping RadioButton set due to nulls or empty map/colorHex.");
            }

            if (!colorSetInRadioGroup) {
                Log.w(TAG, "loadHabitDataForEditing: Loaded color '" + selectedIconColorHex + "' not found or could not be set in colorMap. Defaulting radio to Green.");
                Integer greenButtonId = R.id.radioColorGreen;
                if (radioGroupIconColor != null && colorMap.containsKey(greenButtonId)) {
                    radioGroupIconColor.check(greenButtonId);
                    selectedIconColorHex = colorMap.get(greenButtonId);
                    Log.d(TAG, "loadHabitDataForEditing: Defaulted color to Green. New hex: " + selectedIconColorHex);
                } else if (radioGroupIconColor != null && !colorMap.isEmpty()) {
                    Map.Entry<Integer, String> firstColorEntry = colorMap.entrySet().iterator().next();
                    radioGroupIconColor.check(firstColorEntry.getKey());
                    selectedIconColorHex = firstColorEntry.getValue();
                    Log.w(TAG, "loadHabitDataForEditing: Green not available, defaulted to first color in map: " + selectedIconColorHex);
                } else {
                    Log.e(TAG, "loadHabitDataForEditing: Default Green RadioButton ID not in colorMap or colorMap is empty! Cannot set default color radio button.");
                }
            }
            updateIconPreview(selectedIconName);
        } else {
            Log.e(TAG, "loadHabitDataForEditing: Failed to load habit data for (int) ID: " + habitIdAsInt + ". Habit object from DB is null.");
            Toast.makeText(this, "Error: Could not load habit details for editing.", Toast.LENGTH_LONG).show();
            isEditMode = false;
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
            Log.e(TAG, "Failed to start " + activityClass.getSimpleName() + " from BottomNav or Drawer", e);
            Toast.makeText(AddHabitActivity.this, "Error opening " + activityClass.getSimpleName(), Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeColorMap() {
        colorMap.put(R.id.radioColorYellow, "#D9BC5F");
        colorMap.put(R.id.radioColorOrange, "#CE8964");
        colorMap.put(R.id.radioColorBlue, "#84A2A1");
        colorMap.put(R.id.radioColorGreen, "#A2C394");
        colorMap.put(R.id.radioColorPink, "#BEB0A8");
        Log.d(TAG, "initializeColorMap: Color map initialized.");

        if (radioGroupIconColor != null) {
            int checkedRadioButtonId = radioGroupIconColor.getCheckedRadioButtonId();
            Integer defaultGreenId = R.id.radioColorGreen;

            if (checkedRadioButtonId != -1 && colorMap.containsKey(checkedRadioButtonId)) {
                selectedIconColorHex = colorMap.get(checkedRadioButtonId);
            } else if (colorMap.containsKey(defaultGreenId)){
                radioGroupIconColor.check(defaultGreenId);
                selectedIconColorHex = colorMap.get(defaultGreenId);
            } else if (!colorMap.isEmpty()){
                Map.Entry<Integer, String> firstEntry = colorMap.entrySet().iterator().next();
                radioGroupIconColor.check(firstEntry.getKey());
                selectedIconColorHex = firstEntry.getValue();
            } else {
                selectedIconColorHex = "#A2C394";
            }
        } else {
            selectedIconColorHex = "#A2C394";
        }
        Log.d(TAG, "initializeColorMap: Initial selectedIconColorHex: " + selectedIconColorHex);
    }

    private void setupColorRadioGroupListener() {
        if (radioGroupIconColor == null) {
            Log.e(TAG, "setupColorRadioGroupListener: radioGroupIconColor is null.");
            return;
        }
        radioGroupIconColor.setOnCheckedChangeListener((group, checkedId) -> {
            if (colorMap.containsKey(checkedId)) {
                selectedIconColorHex = colorMap.get(checkedId);
                Log.d(TAG, "ColorRadioGroupListener: Color selected. New hex: " + selectedIconColorHex);
                updateIconPreview(selectedIconName);
            } else {
                Log.w(TAG, "ColorRadioGroupListener: CheckedId " + checkedId + " not in colorMap.");
                selectedIconColorHex = "#A2C394";
                updateIconPreview(selectedIconName);
            }
        });
        Log.d(TAG, "setupColorRadioGroupListener: Listener set.");
    }

    private void setupDrawerContent(NavigationView navigationView) {
        if (navigationView == null) {
            Log.e(TAG, "setupDrawerContent: NavigationView is null.");
            return;
        }
        navigationView.setNavigationItemSelectedListener(
                menuItem -> {
                    selectDrawerItem(menuItem);
                    return true;
                });
    }

    public void selectDrawerItem(MenuItem menuItem) {
        Intent intent = null;
        Class<?> targetActivityClass = null;
        int itemId = menuItem.getItemId();
        boolean finishCurrentActivity = false;

        if (itemId == R.id.nav_home) {
            targetActivityClass = HomeActivity.class;
            intent = new Intent(this, targetActivityClass);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            finishCurrentActivity = true;
        } else if (itemId == R.id.nav_tutorial) {
            targetActivityClass = TrainingActivity1.class;
            intent = new Intent(this, targetActivityClass);
        } else if (itemId == R.id.nav_halo_chat) {
            targetActivityClass = AIConvActivity.class;
            intent = new Intent(this, targetActivityClass);
        } else if (itemId == R.id.nav_add_score) {
            targetActivityClass = AddDataActivity.class;
            intent = new Intent(this, targetActivityClass);
            finishCurrentActivity = true;
        } else if (itemId == R.id.nav_add_habit) {
            Log.d(TAG, "Drawer: Add Habit selected (already here).");
        } else if (itemId == R.id.nav_reminders_pi) {
            targetActivityClass = RemindandPIActivity.class;
            intent = new Intent(this, targetActivityClass);
        } else if (itemId == R.id.nav_edit_data) {
            targetActivityClass = EditDataActivity.class;
            intent = new Intent(this, targetActivityClass);
        }

        if (targetActivityClass != null && intent != null) {
            startActivityWithFlags(targetActivityClass, intent.getFlags());
            if (finishCurrentActivity) {
                finish();
            }
        } else if (itemId != R.id.nav_add_habit) {
            Log.w(TAG, "selectDrawerItem: No intent created for itemId: " + itemId);
        }

        menuItem.setChecked(true);
        if (drawerLayoutAddHabit != null) {
            drawerLayoutAddHabit.closeDrawers();
        }
    }

    private void setDefaultSelectionsForAddMode() {
        Log.d(TAG, "setDefaultSelectionsForAddMode: Setting defaults.");
        editTextHabitName.setText("");
        editTextHabitDescription.setText("");
        editTextHabitGoal.setText("");

        if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) {
            spinnerHabitIcon.setSelection(0);
            selectedIconName = availableIconNames.get(0);
        } else {
            selectedIconName = null;
            Log.w(TAG, "setDefaultSelectionsForAddMode: No icons available.");
        }

        if (radioGroupIconColor != null && colorMap.containsKey(radioGroupIconColor.getCheckedRadioButtonId())) {
            selectedIconColorHex = colorMap.get(radioGroupIconColor.getCheckedRadioButtonId());
        } else if (radioGroupIconColor != null && colorMap.containsKey(R.id.radioColorGreen)) {
            radioGroupIconColor.check(R.id.radioColorGreen);
            selectedIconColorHex = colorMap.get(R.id.radioColorGreen);
        } else {
            selectedIconColorHex = "#A2C394";
        }
        Log.d(TAG, "setDefaultSelectionsForAddMode: Default color hex: " + selectedIconColorHex);
        updateIconPreview(selectedIconName);
    }

    private void setupIconSpinner() {
        if (spinnerHabitIcon == null) {
            Log.e(TAG, "setupIconSpinner: spinnerHabitIcon is null.");
            return;
        }
        availableIconNames = Arrays.asList(
                "icn_happy_face", "icn_study_books", "icn_water",
                "icn_bicycle", "icn_brush", "icn_cash_coin", "icn_checklist",
                "icn_heart", "icn_music_note", "icn_pc_monitor", "icn_people",
                "icn_suitcase", "icn_tag", "icn_tree",
                "icn_1", "icn_2", "icn_3"
        );
        userFriendlyIconNames = Arrays.asList(
                "happy face", "books", "water",
                "bicycle", "brush", "money", "checklist",
                "heart", "music", "monitor", "people",
                "suitcase", "tag", "tree",
                "one", "two", "three"
        );


        if (availableIconNames.size() != userFriendlyIconNames.size()) {
            Log.e(TAG, "setupIconSpinner: Icon name lists size mismatch!");
            Toast.makeText(this, "Error: Icon setup mismatch.", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "setupIconSpinner: Setting up adapter.");

        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, userFriendlyIconNames);
        iconAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitIcon.setAdapter(iconAdapter);

        spinnerHabitIcon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < availableIconNames.size()) {
                    selectedIconName = availableIconNames.get(position);
                    Log.d(TAG, "IconSpinnerListener: Icon selected: '" + selectedIconName + "'");
                    updateIconPreview(selectedIconName);
                } else {
                    Log.w(TAG, "IconSpinnerListener: Invalid position " + position);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (availableIconNames != null && !availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                } else {
                    selectedIconName = null;
                }
                Log.d(TAG, "IconSpinnerListener: Nothing selected, defaulting to: " + selectedIconName);
                updateIconPreview(selectedIconName);
            }
        });

        if (!isEditMode && availableIconNames != null && !availableIconNames.isEmpty()) {
            selectedIconName = availableIconNames.get(0);
            spinnerHabitIcon.setSelection(0);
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
            Log.d(TAG, "updateIconPreview: IconName: '" + iconName + "', ColorHex: '" + selectedIconColorHex + "'. ResID: " + imageResourceId);
            if (imageResourceId != 0) {
                Drawable iconDrawable = ContextCompat.getDrawable(this, imageResourceId);
                if (iconDrawable != null) {
                    Drawable mutableDrawable = DrawableCompat.wrap(iconDrawable.mutate());
                    if (selectedIconColorHex != null && !selectedIconColorHex.isEmpty()) {
                        try {
                            DrawableCompat.setTintMode(mutableDrawable, PorterDuff.Mode.SRC_IN);
                            DrawableCompat.setTint(mutableDrawable, Color.parseColor(selectedIconColorHex));
                        } catch (IllegalArgumentException e) {
                            Log.e(TAG, "updateIconPreview: Invalid color hex: '" + selectedIconColorHex + "'", e);
                        }
                    } else {
                        DrawableCompat.setTintList(mutableDrawable, null);
                    }
                    imageViewIconPreview.setImageDrawable(mutableDrawable);
                    imageViewIconPreview.setVisibility(View.VISIBLE);
                } else {
                    Log.w(TAG, "updateIconPreview: Drawable for iconName: '" + iconName + "' is null.");
                    imageViewIconPreview.setImageResource(android.R.color.darker_gray);
                }
            } else {
                Log.w(TAG, "updateIconPreview: Icon resource ID not found for: '" + iconName + "'.");
                imageViewIconPreview.setImageResource(android.R.color.darker_gray);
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
        editTextHabitName.setError(null);

        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedIconColorHex == null || selectedIconColorHex.isEmpty()) {
            Log.w(TAG, "saveOrUpdateHabit: selectedIconColorHex is null/empty. Defaulting.");
            if (radioGroupIconColor != null && !colorMap.isEmpty() && colorMap.containsKey(R.id.radioColorGreen)) {
                radioGroupIconColor.check(R.id.radioColorGreen);
                selectedIconColorHex = colorMap.get(R.id.radioColorGreen);
            } else {
                selectedIconColorHex = "#A2C394";
            }
        }
        Log.d(TAG, "saveOrUpdateHabit: Name: '" + name + "', Color: '" + selectedIconColorHex + "', Icon: '" + selectedIconName + "'");

        if (isEditMode && currentHabitId != -1L) {
            Log.d(TAG, "saveOrUpdateHabit: Updating habit ID (long): " + currentHabitId);
            if (currentHabitId > Integer.MAX_VALUE || currentHabitId < Integer.MIN_VALUE) {
                Log.e(TAG, "CRITICAL: Habit ID " + currentHabitId + " is out of int range for update!");
                Toast.makeText(this, "Error: Habit ID is too large to update.", Toast.LENGTH_LONG).show();
                return;
            }
            int habitIdAsInt = (int) currentHabitId;
            Log.d(TAG, "saveOrUpdateHabit: Casting Habit ID to int: " + habitIdAsInt + " for DB update.");
            int rowsAffected = dbHelper.updateHabit(habitIdAsInt, name, selectedIconColorHex, description, goal, selectedIconName);
            if (rowsAffected > 0) {
                Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error updating habit.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "saveOrUpdateHabit: Update failed for ID (int) " + habitIdAsInt + ". Rows: " + rowsAffected);
            }
        } else {
            Log.d(TAG, "saveOrUpdateHabit: Saving new habit.");
            long newRowId = dbHelper.insertHabit(name, selectedIconColorHex, description, goal, selectedIconName);
            if (newRowId != -1L) {
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error saving habit.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "saveOrUpdateHabit: Insert failed. Row ID: " + newRowId);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
            dbHelper = null;
        }
        super.onDestroy();
        Log.d(TAG, "onDestroy called.");
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavViewInBarAddHabit != null &&
                bottomNavViewInBarAddHabit.getMenu().findItem(R.id.navigation_add_habit) != null &&
                bottomNavViewInBarAddHabit.getSelectedItemId() != R.id.navigation_add_habit) {
            bottomNavViewInBarAddHabit.setSelectedItemId(R.id.navigation_add_habit);
            Log.d(TAG, "onResume: Set bottomNavViewInBarAddHabit to Add Habit.");
        }
    }
}
