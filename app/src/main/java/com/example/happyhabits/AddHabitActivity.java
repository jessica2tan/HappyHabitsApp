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
    private Spinner spinnerHabitViz; // This is the problematic spinner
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

        // Initialize all views from the layout
        editTextHabitName = findViewById(R.id.editTextHabitName);
        editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
        editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
        spinnerHabitIcon = findViewById(R.id.spinnerHabitIcon);
        imageViewIconPreview = findViewById(R.id.imageViewIconPreview);
        buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
        buttonCancelAddHabit = findViewById(R.id.buttonCancelAddHabit);

        // *** THIS IS THE CRITICAL PART - Ensure spinnerHabitViz is initialized ***
        spinnerHabitViz = findViewById(R.id.spinnerHabitViz); // <<<=== ADD THIS LINE IF MISSING, OR VERIFY THE ID

        // Check if spinnerHabitViz was found. If not, the ID in your XML is likely wrong.
        if (spinnerHabitViz == null) {
            Log.e(TAG, "FATAL ERROR: spinnerHabitViz not found. Check R.id.spinnerHabitViz in activity_add_habit.xml");
            Toast.makeText(this, "Error: Visualization spinner component is missing.", Toast.LENGTH_LONG).show();
            // Optionally, you could finish the activity if this is a critical component
            // finish();
            // return; // Prevent further execution that relies on this spinner
        }


        // Initialize spinners first, then potentially populate them
        setupVizSpinner(); // Now it's safe to call this
        setupIconSpinner();

        // Check if we are in edit mode or add mode
        if (getIntent().hasExtra(EXTRA_EDIT_HABIT_ID)) {
            currentHabitId = getIntent().getIntExtra(EXTRA_EDIT_HABIT_ID, -1);
            if (currentHabitId != -1) {
                setTitle("Edit Habit");
                buttonSaveHabit.setText("Update Habit");
                Log.d(TAG, "Edit mode for Habit ID: " + currentHabitId);
                loadHabitData(currentHabitId);
            } else {
                setTitle("Add New Habit");
                buttonSaveHabit.setText("Save Habit");
                Log.d(TAG, "Add mode (invalid ID received).");
                setDefaultSpinnerSelectionsForAddMode(); // Helper method for clarity
            }
        } else {
            setTitle("Add New Habit");
            buttonSaveHabit.setText("Save Habit");
            Log.d(TAG, "Add mode (no ID received).");
            setDefaultSpinnerSelectionsForAddMode(); // Helper method for clarity
        }

        buttonSaveHabit.setOnClickListener(v -> saveOrUpdateHabit());

        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            finish();
        });
    }

    private void setDefaultSpinnerSelectionsForAddMode() {
        if (spinnerHabitViz != null && vizTypesArray != null && vizTypesArray.length > 0 && selectedVizType == null) {
            selectedVizType = vizTypesArray[0]; // Default to first viz type
            spinnerHabitViz.setSelection(0);
        }
        if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty() && selectedIconName == null) {
            selectedIconName = availableIconNames.get(0); // Default to first icon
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

            if (spinnerHabitViz != null && vizTypesArray != null) { // Null check for safety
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

            if (spinnerHabitIcon != null && availableIconNames != null && !availableIconNames.isEmpty()) { // Null check
                int iconPosition = availableIconNames.indexOf(habit.getImageResourceName());
                if (iconPosition >= 0) {
                    spinnerHabitIcon.setSelection(iconPosition);
                    selectedIconName = habit.getImageResourceName();
                    updateIconPreview(selectedIconName);
                } else {
                    Log.w(TAG, "Icon name from DB ('" + habit.getImageResourceName() + "') not found. Defaulting.");
                    if (!availableIconNames.isEmpty()) { // Ensure not empty before getting 0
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
        // Ensure spinnerHabitViz is not null before proceeding
        if (spinnerHabitViz == null) {
            Log.e(TAG, "setupVizSpinner: spinnerHabitViz is null. Cannot setup adapter.");
            return; // Exit if the spinner wasn't found
        }

        vizTypesArray = new String[]{"line", "bar"};
        ArrayAdapter<String> vizAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, vizTypesArray);
        vizAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitViz.setAdapter(vizAdapter); // This line was causing the crash

        spinnerHabitViz.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedVizType = (String) parent.getItemAtPosition(position);
                Log.d(TAG, "Viz Type selected: " + selectedVizType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (vizTypesArray != null && vizTypesArray.length > 0) {
                    selectedVizType = vizTypesArray[0]; // Default
                } else {
                    selectedVizType = null; // Or handle as an error
                }
            }
        });

        // Initial selection for add mode is now handled in setDefaultSpinnerSelectionsForAddMode
        // or by loadHabitData for edit mode.
        // This specific block can be simplified or removed if defaults are robustly set elsewhere.
        // if (currentHabitId == -1 && vizTypesArray.length > 0 && selectedVizType == null) {
        //     spinnerHabitViz.setSelection(0);
        //     selectedVizType = vizTypesArray[0];
        // }
    }

    private void setupIconSpinner() {
        // Ensure spinnerHabitIcon is not null before proceeding
        if (spinnerHabitIcon == null) {
            Log.e(TAG, "setupIconSpinner: spinnerHabitIcon is null. Cannot setup adapter.");
            return; // Exit if the spinner wasn't found
        }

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
                if (availableIconNames != null && !availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0);
                    updateIconPreview(selectedIconName);
                } else {
                    selectedIconName = null; // or handle as an error
                }
            }
        });
        // Initial selection for add mode is now handled in setDefaultSpinnerSelectionsForAddMode
        // or by loadHabitData for edit mode.
    }

    private void updateIconPreview(String iconName) {
        if (imageViewIconPreview == null) { // Safety check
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
                imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Placeholder
                imageViewIconPreview.setVisibility(View.VISIBLE);
            }
        } else {
            imageViewIconPreview.setImageResource(android.R.color.transparent);
            imageViewIconPreview.setVisibility(View.GONE);
        }
    }

    private void saveOrUpdateHabit() {
        // Ensure critical views are not null before trying to get text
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

        // Check selectedVizType (already derived from spinner selection or default)
        if (selectedVizType == null || selectedVizType.isEmpty()) {
            Toast.makeText(this, "Please select a visualization type.", Toast.LENGTH_SHORT).show();
            // Attempt to set a default if spinner is available and has items
            if (spinnerHabitViz.getAdapter() != null && spinnerHabitViz.getAdapter().getCount() > 0) {
                spinnerHabitViz.setSelection(0); // This might trigger onItemSelected
                selectedVizType = (String) spinnerHabitViz.getItemAtPosition(0); // Re-assign if needed
                Log.w(TAG, "Defaulted viz type during save because it was null/empty.");
            } else {
                Log.e(TAG, "Cannot save, viz type is null and no defaults available from spinner.");
                return;
            }
        }

        // Check selectedIconName (already derived from spinner selection or default)
        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            if (spinnerHabitIcon.getAdapter() != null && spinnerHabitIcon.getAdapter().getCount() > 0) {
                spinnerHabitIcon.setSelection(0); // This might trigger onItemSelected
                selectedIconName = availableIconNames.get(0); // Re-assign if needed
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
                finish();
            } else {
                Toast.makeText(this, "Error updating habit.", Toast.LENGTH_LONG).show();
            }
        } else {
            Log.d(TAG, "Attempting to save new habit. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            long newRowId = dbHelper.insertHabit(name, selectedVizType, description, goal, selectedIconName);
            if (newRowId != -1) {
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_LONG).show();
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
}
