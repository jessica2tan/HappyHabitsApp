package com.example.happyhabits;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.happyhabits.database.HabitDbHelper;
import com.example.happyhabits.model.Habit; // Import the Habit model
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddHabitActivity extends AppCompatActivity {

    private static final String TAG = "AddHabitActivity";

    private EditText editTextHabitName;
    private Spinner spinnerHabitViz;
    private EditText editTextHabitDescription;
    private EditText editTextHabitGoal;
    private Spinner spinnerHabitIcon;
    private ImageView imageViewIconPreview;
    private Button buttonSaveHabit;
    private Button buttonCancelAddHabit;

    private HabitDbHelper dbHelper;
    private List<String> availableIconNames;
    private String selectedIconName = null;
    private String selectedVizType = null;

    public static final String EXTRA_EDIT_HABIT_ID = "EDIT_HABIT_ID";
    private int currentHabitId = -1; // -1 indicates add mode, otherwise it's the ID of habit to edit
    private String[] vizTypesArray; // To store viz types for easy lookup

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        dbHelper = new HabitDbHelper(this);

        editTextHabitName = findViewById(R.id.editTextHabitName);
        spinnerHabitViz = findViewById(R.id.spinnerHabitViz);
        editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
        editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
        spinnerHabitIcon = findViewById(R.id.spinnerHabitIcon);
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);

        // Initialize spinners first, then potentially populate them
        setupVizSpinner();
        setupIconSpinner();

        // Check if we are in edit mode or add mode
        if (getIntent().hasExtra(EXTRA_EDIT_HABIT_ID)) {
            currentHabitId = getIntent().getIntExtra(EXTRA_EDIT_HABIT_ID, -1);
            if (currentHabitId != -1) {
                // We are in edit mode
                setTitle("Edit Habit"); // Optional: Change activity title
                buttonSaveHabit.setText("Update Habit"); // Optional: Change button text
                Log.d(TAG, "Edit mode for Habit ID: " + currentHabitId);
                loadHabitData(currentHabitId);
            } else {
                // ID was passed as -1, treat as add mode
                setTitle("Add New Habit");
                buttonSaveHabit.setText("Save Habit");
                Log.d(TAG, "Add mode (invalid ID received).");
            }
        } else {
            // No ID passed, we are in add mode
            setTitle("Add New Habit");
            buttonSaveHabit.setText("Save Habit");
            Log.d(TAG, "Add mode (no ID received).");
            // Set default selections for spinners in add mode if not already set by setup methods
            if (vizTypesArray != null && vizTypesArray.length > 0 && selectedVizType == null) {
                selectedVizType = vizTypesArray[0]; // Default to first viz type
                spinnerHabitViz.setSelection(0);
            }
            if (!availableIconNames.isEmpty() && selectedIconName == null) {
                selectedIconName = availableIconNames.get(0); // Default to first icon
                spinnerHabitIcon.setSelection(0);
                updateIconPreview(selectedIconName);
            }
        }

        buttonSaveHabit.setOnClickListener(v -> saveOrUpdateHabit());

        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            finish();
        });
    }

    private void loadHabitData(int habitId) {
        Habit habit = dbHelper.getHabitById(habitId); // You will need to create this method in HabitDbHelper
        if (habit != null) {
            editTextHabitName.setText(habit.getName());
            editTextHabitDescription.setText(habit.getDescription());
            editTextHabitGoal.setText(habit.getGoal());

            // Set spinner selections for vizType
            if (vizTypesArray != null) {
                int vizPosition = Arrays.asList(vizTypesArray).indexOf(habit.getVizType());
                if (vizPosition >= 0) {
                    spinnerHabitViz.setSelection(vizPosition);
                    selectedVizType = habit.getVizType(); // Explicitly set selectedVizType
                } else {
                    Log.w(TAG, "Viz type from DB ('" + habit.getVizType() + "') not found in spinner options. Defaulting.");
                    if (vizTypesArray.length > 0) {
                        spinnerHabitViz.setSelection(0);
                        selectedVizType = vizTypesArray[0];
                    }
                }
            }


            // Set spinner selections for iconName
            if (availableIconNames != null && !availableIconNames.isEmpty()) {
                int iconPosition = availableIconNames.indexOf(habit.getImageResourceName());
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                    selectedIconName = habit.getImageResourceName();
                    updateIconPreview(selectedIconName);
                } else {
                    Log.w(TAG, "Icon name from DB ('" + habit.getImageResourceName() + "') not found in spinner options. Defaulting.");
                    spinnerHabitIcon.setSelection(0); // Default to the first icon
                    selectedIconName = availableIconNames.get(0);
                    updateIconPreview(selectedIconName);
                }
            }
        } else {
            Toast.makeText(this, "Error loading habit details.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Could not load habit with ID: " + habitId + ". Finishing activity.");
            finish(); // Finish if habit can't be loaded
        }
    }

    private void setupVizSpinner() {
        // Defined vizTypesArray at class level for use in loadHabitData
        vizTypesArray = new String[]{"line", "bar"}; // Consider moving to R.array.viz_types if you use it elsewhere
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
                if (vizTypesArray.length > 0) {
                    selectedVizType = vizTypesArray[0]; // Default
                }
            }
        });
        // Set initial selection only if not in edit mode (handled by loadHabitData later)
        // And ensure it's not overriding a value already set by loadHabitData if onCreate logic flow changes
        if (currentHabitId == -1 && vizTypesArray.length > 0) {
            spinnerHabitViz.setSelection(0); // Default selection for add mode
            selectedVizType = vizTypesArray[0];
        }
    }

    private void setupIconSpinner() {
        availableIconNames = Arrays.asList(
                "icon1", "icon2", "icon3", "icon4",
                "icon5", "icon6", "icon7"
        );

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
                if (!availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                    updateIconPreview(selectedIconName);
                }
            }
        });

        // Set initial selection only if not in edit mode (handled by loadHabitData later)
        // And ensure it's not overriding a value already set by loadHabitData if onCreate logic flow changes
        if (currentHabitId == -1 && !availableIconNames.isEmpty()) {
            spinnerHabitIcon.setSelection(0); // Default selection for add mode
            selectedIconName = availableIconNames.get(0);
            updateIconPreview(selectedIconName);
        }
    }

    private void updateIconPreview(String iconName) {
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
            imageViewIconPreview.setVisibility(View.GONE); // Hide if no icon/transparent
        }
    }

    // Renamed from saveHabit to be more descriptive
    private void saveOrUpdateHabit() {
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
            // Attempt to set a default if none was somehow selected and vizTypesArray exists
            if (vizTypesArray != null && vizTypesArray.length > 0) {
                spinnerHabitViz.setSelection(0);
                selectedVizType = vizTypesArray[0];
                Log.w(TAG, "Defaulted viz type because it was null/empty during save.");
            } else {
                Log.e(TAG, "Cannot save, viz type is null and no defaults available.");
                return;
            }
        }

        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            // Attempt to set a default if none was somehow selected and availableIconNames exists
            if (availableIconNames != null && !availableIconNames.isEmpty()) {
                spinnerHabitIcon.setSelection(0);
                selectedIconName = availableIconNames.get(0);
                updateIconPreview(selectedIconName);
                Log.w(TAG, "Defaulted icon name because it was null/empty during save.");
            } else {
                Log.e(TAG, "Cannot save, icon name is null and no defaults available.");
                return;
            }
        }

        if (currentHabitId != -1) {
            // Update existing habit
            Log.d(TAG, "Attempting to update habit ID: " + currentHabitId + ". Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            // You'll need an updateHabit method in HabitDbHelper.
            // It should return the number of rows affected (e.g., 1 if successful, 0 if not).
            int rowsAffected = dbHelper.updateHabit(currentHabitId, name, selectedVizType, description, goal, selectedIconName);

            if (rowsAffected > 0) {
                Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_LONG).show();
                Log.d(TAG, "Habit updated successfully. ID: " + currentHabitId);
                finish(); // Go back to the previous screen
            } else {
                Toast.makeText(this, "Error updating habit. No rows affected or DB error.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Error updating habit ID: " + currentHabitId + ". Rows affected: " + rowsAffected);
            }
        } else {
            // Insert new habit (existing logic)
            Log.d(TAG, "Attempting to save new habit. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            long newRowId = dbHelper.insertHabit(name, selectedVizType, description, goal, selectedIconName);

            if (newRowId != -1) {
                Toast.makeText(this, "Habit saved with ID: " + newRowId, Toast.LENGTH_LONG).show();
                Log.d(TAG, "Habit saved successfully. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
                finish(); // Go back to the previous screen
            } else {
                Toast.makeText(this, "Error saving habit.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Error saving new habit to database.");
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
}