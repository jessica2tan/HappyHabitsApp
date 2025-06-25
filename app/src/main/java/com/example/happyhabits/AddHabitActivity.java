package com.example.happyhabits;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.happyhabits.database.HabitContract;
import com.example.happyhabits.database.HabitDbHelper;

public class AddHabitActivity extends AppCompatActivity {

    private static final String TAG = "NAV_DEBUG";

    private HabitDbHelper dbHelper;
    private EditText editTextHabitName;
    private Spinner spinnerHabitViz;
    private EditText editTextHabitDescription;
    private EditText editTextHabitGoal;
    private Button buttonSaveHabit;
    private Button buttonGoBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "AddHabitActivity: onCreate() - STARTED");

        try {
            setContentView(R.layout.activity_add_habit);
            Log.d(TAG, "AddHabitActivity: setContentView(R.layout.activity_add_habit) SUCCESS");

            dbHelper = new HabitDbHelper(this);

            editTextHabitName = findViewById(R.id.editTextHabitName);
            spinnerHabitViz = findViewById(R.id.spinnerHabitViz); // <<<< Initialize Spinner
            editTextHabitDescription = findViewById(R.id.editTextHabitDescription);
            editTextHabitGoal = findViewById(R.id.editTextHabitGoal);
            buttonSaveHabit = findViewById(R.id.buttonSaveHabit);
            buttonGoBack = findViewById(R.id.buttonGoBack); // <<<< Initialize Back Button

            // Setup Spinner
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                    R.array.visualization_options, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerHabitViz.setAdapter(adapter);

            if (editTextHabitName == null) Log.e(TAG, "AddHabitActivity: editTextHabitName is NULL!");
            if (spinnerHabitViz == null) Log.e(TAG, "AddHabitActivity: spinnerHabitViz is NULL!"); // Check Spinner
            if (buttonSaveHabit == null) Log.e(TAG, "AddHabitActivity: buttonSaveHabit is NULL!");
            if (buttonGoBack == null) Log.e(TAG, "AddHabitActivity: buttonGoBack is NULL!");


            if (buttonSaveHabit != null) {
                buttonSaveHabit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d(TAG, "AddHabitActivity: Save button CLICKED!");
                        insertHabit();
                    }
                });
            } else {
                Log.e(TAG, "AddHabitActivity: buttonSaveHabit was not found, cannot set listener.");
            }

            if (buttonGoBack != null) {
                buttonGoBack.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d(TAG, "AddHabitActivity: Go Back button CLICKED!");
                        finish();
                    }
                });
            } else {
                Log.e(TAG, "AddHabitActivity: buttonGoBack was not found, cannot set listener.");
            }

        } catch (Exception e) {
            Log.e(TAG, "AddHabitActivity: ERROR in onCreate", e);
        }
    }

    private void insertHabit() {
        Log.d(TAG, "AddHabitActivity: insertHabit() called.");
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            String name = editTextHabitName.getText().toString().trim();
            String viz = spinnerHabitViz.getSelectedItem().toString(); // <<<< Get value from Spinner
            String description = editTextHabitDescription.getText().toString().trim();
            String goal = editTextHabitGoal.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Habit name cannot be empty", Toast.LENGTH_SHORT).show();
                Log.w(TAG, "AddHabitActivity: Habit name empty, insert aborted.");
                return;
            }
            if (viz.isEmpty()) {
                Toast.makeText(this, "Please select a visualization type", Toast.LENGTH_SHORT).show();
                return;
            }


            ContentValues values = new ContentValues();
            values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
            values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, viz); // <<<< Save Spinner value
            values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
            values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);

            long newRowId = db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);

            if (newRowId != -1) {
                Toast.makeText(this, "Habit saved!", Toast.LENGTH_SHORT).show(); // Simplified message
                Log.i(TAG, "AddHabitActivity: Habit saved successfully. Row ID: " + newRowId);
                editTextHabitName.getText().clear();
                spinnerHabitViz.setSelection(0); // Reset spinner to the first item
                editTextHabitDescription.getText().clear();
                editTextHabitGoal.getText().clear();
            } else {
                Toast.makeText(this, "Error saving habit", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "AddHabitActivity: Error saving habit, newRowId = -1");
            }
        } catch (Exception e) {
            Log.e(TAG, "AddHabitActivity: ERROR during insertHabit", e);
            Toast.makeText(this, "Critical error saving habit.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "AddHabitActivity: onDestroy called.");
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}