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
    private List<String> availableIconNames; // These are the actual resource names
    private String selectedIconName = null;
    private String selectedVizType = null;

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

        setupVizSpinner();
        setupIconSpinner(); // This will now use your icon names

        buttonSaveHabit.setOnClickListener(v -> saveHabit());

        buttonCancelAddHabit.setOnClickListener(v -> {
            Log.d(TAG, "Cancel button clicked. Finishing activity.");
            finish();
        });
    }

    private void setupVizSpinner() {
        String[] vizTypes = new String[]{"line", "bar"};
        ArrayAdapter<String> vizAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, vizTypes);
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
                if (vizTypes.length > 0) {
                    selectedVizType = vizTypes[0]; // Default
                }
            }
        });
        if (vizTypes.length > 0) {
            selectedVizType = vizTypes[0];
        }
    }

    private void setupIconSpinner() {
        // --- THIS IS THE KEY CHANGE ---
        // Use your actual drawable resource names (without .png extension)
        availableIconNames = Arrays.asList(
                "icon1", "icon2", "icon3", "icon4",
                "icon5", "icon6", "icon7"
                // Add "default_icon" if you have a default_icon.png and want it as an option
        );

        // Create user-friendly names for the dropdown if desired
        List<String> userFriendlyIconNames = new ArrayList<>();
        for (String iconName : availableIconNames) {
            // Example: "icon1" becomes "Icon 1"
            String friendlyName = iconName.substring(0, 1).toUpperCase() + iconName.substring(1); // Capitalize first letter
            if (iconName.matches("icon\\d+")) { // If it's "icon" followed by a number
                friendlyName = "Icon " + iconName.substring(4);
            }
            userFriendlyIconNames.add(friendlyName);
        }
        // --- END OF KEY CHANGE ---


        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, userFriendlyIconNames); // Use friendly names for display
        iconAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHabitIcon.setAdapter(iconAdapter);

        spinnerHabitIcon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // When an item is selected, get the *actual* resource name
                selectedIconName = availableIconNames.get(position);
                Log.d(TAG, "Icon selected (actual name): " + selectedIconName);
                updateIconPreview(selectedIconName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (!availableIconNames.isEmpty()) {
                    selectedIconName = availableIconNames.get(0); // Default to the first actual name
                    updateIconPreview(selectedIconName);
                }
            }
        });

        // Set initial selection and preview
        if (!availableIconNames.isEmpty()) {
            selectedIconName = availableIconNames.get(0); // Select the first actual icon name
            spinnerHabitIcon.setSelection(0); // Ensure spinner UI matches selection
            updateIconPreview(selectedIconName);
        }
    }

    private void updateIconPreview(String iconName) {
        if (iconName != null && !iconName.isEmpty()) {
            // Get the resource ID using the actual iconName (e.g., "icon1")
            int imageResourceId = getResources().getIdentifier(iconName, "drawable", getPackageName());
            if (imageResourceId != 0) { // 0 means resource not found
                imageViewIconPreview.setImageResource(imageResourceId);
                imageViewIconPreview.setVisibility(View.VISIBLE);
            } else {
                Log.w(TAG, "Drawable resource not found for preview: " + iconName);
                // Clear or set a default placeholder if the specific icon isn't found
                imageViewIconPreview.setImageResource(android.R.color.darker_gray); // Example placeholder
                imageViewIconPreview.setVisibility(View.VISIBLE); // Keep it visible to show placeholder
            }
        } else {
            imageViewIconPreview.setImageResource(android.R.color.transparent); // No icon selected
        }
    }

    private void saveHabit() {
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
            return;
        }

        // selectedIconName will be the actual resource name like "icon1", "icon2", etc.
        if (selectedIconName == null || selectedIconName.isEmpty()) {
            Toast.makeText(this, "Please select an icon.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Attempting to save habit. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
        long newRowId = dbHelper.insertHabit(name, selectedVizType, description, goal, selectedIconName);

        if (newRowId != -1) {
            Toast.makeText(this, "Habit saved with ID: " + newRowId, Toast.LENGTH_LONG).show();
            Log.d(TAG, "Habit saved successfully. Name: " + name + ", Viz: " + selectedVizType + ", Icon: " + selectedIconName);
            finish();
        } else {
            Toast.makeText(this, "Error saving habit.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Error saving habit to database.");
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