package com.example.happyhabits;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem; // Required for Toolbar back button
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Correct import
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import com.example.happyhabits.alarms.HabitAlarmScheduler;

public class RemindandPIActivity extends AppCompatActivity {

    private static final String TAG = "RemindPIActivity";
    private static final String PREFS_NAME = "RemindAndPIPrefs";

    // Reminder IDs (Must be unique across your app for AlarmManager)
    private static final int REMINDER_ID_HAPPY_LIFE_TRACKER = 1001; // Example ID
    private static final int REMINDER_ID_CUSTOM_2 = 1002;          // Example ID
    private static final int REMINDER_ID_CUSTOM_3 = 1003;          // Example ID

    // Personal Info
    private TextInputEditText etName, etBirthdate, etAboutMe;
    private Calendar birthdateCalendar;

    // Reminder 1 (Happy Life Tracker)
    private SwitchMaterial switchReminder1;
    private TextView tvReminder1Time;
    private int reminder1Hour = 18, reminder1Minute = 0; // Default 6:00 PM

    // Reminder 2
    private SwitchMaterial switchReminder2;
    private LinearLayout layoutReminder2Controls;
    private TextView tvReminder2Time;
    private Spinner spinnerReminder2Cadence, spinnerReminder2DayOfWeek, spinnerReminder2DayOfMonth;
    private TextInputEditText etReminder2Message;
    private int reminder2Hour = -1, reminder2Minute = -1;
    private String reminder2Cadence = "Daily";
    private int reminder2DayOfWeek = Calendar.SUNDAY;
    private int reminder2DayOfMonth = 1;

    // Reminder 3
    private SwitchMaterial switchReminder3;
    private LinearLayout layoutReminder3Controls;
    private TextView tvReminder3Time;
    private Spinner spinnerReminder3Cadence, spinnerReminder3DayOfWeek, spinnerReminder3DayOfMonth;
    private TextInputEditText etReminder3Message;
    private int reminder3Hour = -1, reminder3Minute = -1;
    private String reminder3Cadence = "Daily";
    private int reminder3DayOfWeek = Calendar.SUNDAY;
    private int reminder3DayOfMonth = 1;

    private Button btnSaveRemindersPI;
    private HabitAlarmScheduler alarmScheduler;
    private SharedPreferences sharedPreferences;

    private BottomNavigationView bottomNavigationView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remindandpi);

        Toolbar toolbar = findViewById(R.id.toolbar_remind_pi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show back button
            getSupportActionBar().setTitle("Profile & Reminders"); // Set title if not set in XML
        }

        alarmScheduler = new HabitAlarmScheduler(this);
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        birthdateCalendar = Calendar.getInstance();

        initializeViews();
        loadPreferences();
        setupListeners();
        setupBottomNavigationView();
    }

    private void initializeViews() {
        // Personal Info
        etName = findViewById(R.id.etName);
        etBirthdate = findViewById(R.id.etBirthdate);
        etAboutMe = findViewById(R.id.etAboutMe);

        // Reminder 1
        switchReminder1 = findViewById(R.id.switchReminder1);
        tvReminder1Time = findViewById(R.id.tvReminder1Time);

        // Reminder 2
        switchReminder2 = findViewById(R.id.switchReminder2);
        layoutReminder2Controls = findViewById(R.id.layoutReminder2Controls);
        tvReminder2Time = findViewById(R.id.tvReminder2Time);
        spinnerReminder2Cadence = findViewById(R.id.spinnerReminder2Cadence);
        spinnerReminder2DayOfWeek = findViewById(R.id.spinnerReminder2DayOfWeek);
        spinnerReminder2DayOfMonth = findViewById(R.id.spinnerReminder2DayOfMonth);
        etReminder2Message = findViewById(R.id.etReminder2Message);
        populateDayOfMonthSpinner(spinnerReminder2DayOfMonth);

        // Reminder 3
        switchReminder3 = findViewById(R.id.switchReminder3);
        layoutReminder3Controls = findViewById(R.id.layoutReminder3Controls);
        tvReminder3Time = findViewById(R.id.tvReminder3Time);
        spinnerReminder3Cadence = findViewById(R.id.spinnerReminder3Cadence);
        spinnerReminder3DayOfWeek = findViewById(R.id.spinnerReminder3DayOfWeek);
        spinnerReminder3DayOfMonth = findViewById(R.id.spinnerReminder3DayOfMonth);
        etReminder3Message = findViewById(R.id.etReminder3Message);
        populateDayOfMonthSpinner(spinnerReminder3DayOfMonth);

        btnSaveRemindersPI = findViewById(R.id.btnSaveRemindersPI);
        bottomNavigationView = findViewById(R.id.bottom_navigation_remind_pi);
    }

    private void populateDayOfMonthSpinner(Spinner spinner) {
        List<String> days = new ArrayList<>();
        for (int i = 1; i <= 31; i++) {
            days.add(String.valueOf(i));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupListeners() {
        etBirthdate.setOnClickListener(v -> showDatePickerDialog());

        switchReminder1.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // UI update for time picker can be implicit, or you can disable tvReminder1Time if !isChecked
        });
        tvReminder1Time.setOnClickListener(v -> {
            if (switchReminder1.isChecked()) { // Only show if enabled
                showTimePickerDialog(REMINDER_ID_HAPPY_LIFE_TRACKER, reminder1Hour, reminder1Minute);
            }
        });

        setupCustomReminderListeners(REMINDER_ID_CUSTOM_2, switchReminder2, layoutReminder2Controls, tvReminder2Time,
                spinnerReminder2Cadence, spinnerReminder2DayOfWeek, spinnerReminder2DayOfMonth);

        setupCustomReminderListeners(REMINDER_ID_CUSTOM_3, switchReminder3, layoutReminder3Controls, tvReminder3Time,
                spinnerReminder3Cadence, spinnerReminder3DayOfWeek, spinnerReminder3DayOfMonth);

        btnSaveRemindersPI.setOnClickListener(v -> saveSettingsAndScheduleAlarms());
    }

    private void setupCustomReminderListeners(final int reminderId, SwitchMaterial switchControl, LinearLayout controlsLayout,
                                              TextView timeTextView, Spinner cadenceSpinner,
                                              Spinner dayOfWeekSpinner, Spinner dayOfMonthSpinner) {
        switchControl.setOnCheckedChangeListener((buttonView, isChecked) -> {
            controlsLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) {
                // Optionally reset the time if the reminder is disabled
                if (reminderId == REMINDER_ID_CUSTOM_2) {
                    reminder2Hour = -1; reminder2Minute = -1; timeTextView.setText("Not Set");
                } else if (reminderId == REMINDER_ID_CUSTOM_3) {
                    reminder3Hour = -1; reminder3Minute = -1; timeTextView.setText("Not Set");
                }
            }
        });

        timeTextView.setOnClickListener(v -> {
            if (switchControl.isChecked()) {
                int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                int currentMinute = Calendar.getInstance().get(Calendar.MINUTE);
                if (reminderId == REMINDER_ID_CUSTOM_2 && reminder2Hour != -1) {
                    currentHour = reminder2Hour; currentMinute = reminder2Minute;
                } else if (reminderId == REMINDER_ID_CUSTOM_3 && reminder3Hour != -1) {
                    currentHour = reminder3Hour; currentMinute = reminder3Minute;
                }
                showTimePickerDialog(reminderId, currentHour, currentMinute);
            }
        });

        cadenceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCadence = parent.getItemAtPosition(position).toString();
                if (reminderId == REMINDER_ID_CUSTOM_2) reminder2Cadence = selectedCadence;
                else if (reminderId == REMINDER_ID_CUSTOM_3) reminder3Cadence = selectedCadence;
                updateReminderCadenceVisibility(selectedCadence, dayOfWeekSpinner, dayOfMonthSpinner);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        // Day of week/month spinners are handled by their visibility and saved values.
        // Their selected item listeners will trigger if you need to react to changes immediately.
    }


    private void updateReminderCadenceVisibility(String cadence, Spinner dayOfWeekSpinner, Spinner dayOfMonthSpinner) {
        switch (cadence.toLowerCase(Locale.ROOT)) {
            case "weekly":
                dayOfWeekSpinner.setVisibility(View.VISIBLE);
                dayOfMonthSpinner.setVisibility(View.GONE);
                break;
            case "monthly":
                dayOfWeekSpinner.setVisibility(View.GONE);
                dayOfMonthSpinner.setVisibility(View.VISIBLE);
                break;
            case "daily":
            default:
                dayOfWeekSpinner.setVisibility(View.GONE);
                dayOfMonthSpinner.setVisibility(View.GONE);
                break;
        }
    }

    private void showDatePickerDialog() {
        Calendar calToShow = (Calendar) birthdateCalendar.clone(); // Use current or saved date
        if (etBirthdate.getText().toString().isEmpty()) { // If no date set, use today
            calToShow = Calendar.getInstance();
        }

        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            birthdateCalendar.set(Calendar.YEAR, year);
            birthdateCalendar.set(Calendar.MONTH, month);
            birthdateCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateBirthdateLabel();
        };

        new DatePickerDialog(this, dateSetListener,
                calToShow.get(Calendar.YEAR),
                calToShow.get(Calendar.MONTH),
                calToShow.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateBirthdateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        etBirthdate.setText(sdf.format(birthdateCalendar.getTime()));
    }

    private void showTimePickerDialog(final int reminderId, int initialHour, int initialMinute) {
        TimePickerDialog.OnTimeSetListener timeSetListener = (view, hourOfDay, minute) -> {
            String timeString = String.format(Locale.getDefault(), "%02d:%02d %s", (hourOfDay == 0 || hourOfDay == 12) ? 12 : hourOfDay % 12, minute, hourOfDay < 12 ? "AM" : "PM");
            switch (reminderId) {
                case REMINDER_ID_HAPPY_LIFE_TRACKER:
                    reminder1Hour = hourOfDay;
                    reminder1Minute = minute;
                    tvReminder1Time.setText(timeString);
                    break;
                case REMINDER_ID_CUSTOM_2:
                    reminder2Hour = hourOfDay;
                    reminder2Minute = minute;
                    tvReminder2Time.setText(timeString);
                    break;
                case REMINDER_ID_CUSTOM_3:
                    reminder3Hour = hourOfDay;
                    reminder3Minute = minute;
                    tvReminder3Time.setText(timeString);
                    break;
            }
        };
        new TimePickerDialog(this, timeSetListener, initialHour, initialMinute, false).show(); // false for AM/PM, true for 24hr
    }

    private void loadPreferences() {
        SharedPreferences.Editor editor = sharedPreferences.edit(); // Used for applying defaults if not set

        etName.setText(sharedPreferences.getString("userName", ""));
        String savedBirthdate = sharedPreferences.getString("userBirthdate", "");
        if (!savedBirthdate.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                birthdateCalendar.setTime(sdf.parse(savedBirthdate)); // Ensure sdf.parse is not null
                updateBirthdateLabel();
            } catch (ParseException e) { Log.e(TAG, "Error parsing saved birthdate", e);}
        }
        etAboutMe.setText(sharedPreferences.getString("userAboutMe", ""));

        // Reminder 1
        switchReminder1.setChecked(sharedPreferences.getBoolean("reminder1Enabled", true));
        reminder1Hour = sharedPreferences.getInt("reminder1Hour", 18); // Default 6 PM
        reminder1Minute = sharedPreferences.getInt("reminder1Minute", 0);
        tvReminder1Time.setText(String.format(Locale.getDefault(), "%02d:%02d %s", (reminder1Hour == 0 || reminder1Hour == 12) ? 12 : reminder1Hour % 12, reminder1Minute, reminder1Hour < 12 ? "AM" : "PM"));

        // Reminder 2
        switchReminder2.setChecked(sharedPreferences.getBoolean("reminder2Enabled", false));
        layoutReminder2Controls.setVisibility(switchReminder2.isChecked() ? View.VISIBLE : View.GONE);
        reminder2Hour = sharedPreferences.getInt("reminder2Hour", -1);
        reminder2Minute = sharedPreferences.getInt("reminder2Minute", -1);
        updateTextViewTime(tvReminder2Time, reminder2Hour, reminder2Minute);
        reminder2Cadence = sharedPreferences.getString("reminder2Cadence", "Daily");
        setSpinnerSelection(spinnerReminder2Cadence, getResources().getStringArray(R.array.reminder_cadence_options), reminder2Cadence);
        reminder2DayOfWeek = sharedPreferences.getInt("reminder2DayOfWeek", Calendar.SUNDAY); // Calendar.SUNDAY is 1
        spinnerReminder2DayOfWeek.setSelection(Math.max(0, reminder2DayOfWeek -1)); // Spinner is 0-indexed
        reminder2DayOfMonth = sharedPreferences.getInt("reminder2DayOfMonth", 1); // Day 1-31
        spinnerReminder2DayOfMonth.setSelection(Math.max(0, reminder2DayOfMonth -1)); // Spinner is 0-indexed
        etReminder2Message.setText(sharedPreferences.getString("reminder2Message", "Time to log your Habit!"));
        updateReminderCadenceVisibility(reminder2Cadence, spinnerReminder2DayOfWeek, spinnerReminder2DayOfMonth);

        // Reminder 3
        switchReminder3.setChecked(sharedPreferences.getBoolean("reminder3Enabled", false));
        layoutReminder3Controls.setVisibility(switchReminder3.isChecked() ? View.VISIBLE : View.GONE);
        reminder3Hour = sharedPreferences.getInt("reminder3Hour", -1);
        reminder3Minute = sharedPreferences.getInt("reminder3Minute", -1);
        updateTextViewTime(tvReminder3Time, reminder3Hour, reminder3Minute);
        reminder3Cadence = sharedPreferences.getString("reminder3Cadence", "Daily");
        setSpinnerSelection(spinnerReminder3Cadence, getResources().getStringArray(R.array.reminder_cadence_options), reminder3Cadence);
        reminder3DayOfWeek = sharedPreferences.getInt("reminder3DayOfWeek", Calendar.SUNDAY);
        spinnerReminder3DayOfWeek.setSelection(Math.max(0, reminder3DayOfWeek -1));
        reminder3DayOfMonth = sharedPreferences.getInt("reminder3DayOfMonth", 1);
        spinnerReminder3DayOfMonth.setSelection(Math.max(0, reminder3DayOfMonth -1));
        etReminder3Message.setText(sharedPreferences.getString("reminder3Message", "Time to log your Habit!"));
        updateReminderCadenceVisibility(reminder3Cadence, spinnerReminder3DayOfWeek, spinnerReminder3DayOfMonth);

        editor.apply(); // Apply any defaults if this was the first load
    }

    private void updateTextViewTime(TextView textView, int hour, int minute) {
        if (hour != -1 && minute != -1) {
            textView.setText(String.format(Locale.getDefault(), "%02d:%02d %s", (hour == 0 || hour == 12) ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM"));
        } else {
            textView.setText("Not Set");
        }
    }

    private void setSpinnerSelection(Spinner spinner, String[] allValues, String valueToSet) {
        for (int i = 0; i < allValues.length; i++) {
            if (allValues[i].equalsIgnoreCase(valueToSet)) {
                spinner.setSelection(i);
                return;
            }
        }
        spinner.setSelection(0); // Default to first item if not found
    }


    private void saveSettingsAndScheduleAlarms() {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Save Personal Info
        editor.putString("userName", etName.getText().toString());
        editor.putString("userBirthdate", etBirthdate.getText().toString());
        editor.putString("userAboutMe", etAboutMe.getText().toString());

        // Save and Schedule/Cancel Reminder 1
        editor.putBoolean("reminder1Enabled", switchReminder1.isChecked());
        editor.putInt("reminder1Hour", reminder1Hour);
        editor.putInt("reminder1Minute", reminder1Minute);
        if (switchReminder1.isChecked()) {
            // NOTE: For the "Happy Life Tracker" habit, the title and message are fixed.
            // If this needs to open a specific habit, you'd pass a habitId or other identifier here.
            alarmScheduler.scheduleDailyAlarm(REMINDER_ID_HAPPY_LIFE_TRACKER,
                    reminder1Hour, reminder1Minute,
                    "Happy Life Tracker", "Time to add data to your Happy Life Tracker Habit",
                    -1L); // -1L for generic, or actual habit ID
        } else {
            alarmScheduler.cancelAlarm(REMINDER_ID_HAPPY_LIFE_TRACKER);
        }

        // Save and Schedule/Cancel Reminder 2
        editor.putBoolean("reminder2Enabled", switchReminder2.isChecked());
        editor.putInt("reminder2Hour", reminder2Hour);
        editor.putInt("reminder2Minute", reminder2Minute);
        editor.putString("reminder2Cadence", reminder2Cadence);
        reminder2DayOfWeek = spinnerReminder2DayOfWeek.getSelectedItemPosition() + 1; // Store as 1-7 (Calendar.SUNDAY-SATURDAY)
        editor.putInt("reminder2DayOfWeek", reminder2DayOfWeek);
        reminder2DayOfMonth = spinnerReminder2DayOfMonth.getSelectedItemPosition() + 1; // Store as 1-31
        editor.putInt("reminder2DayOfMonth", reminder2DayOfMonth);
        String r2Message = etReminder2Message.getText().toString().isEmpty() ? "Time to log your Habit!" : etReminder2Message.getText().toString();
        editor.putString("reminder2Message", r2Message);

        if (switchReminder2.isChecked() && reminder2Hour != -1) {
            scheduleCustomAlarm(REMINDER_ID_CUSTOM_2, reminder2Hour, reminder2Minute,
                    reminder2Cadence, reminder2DayOfWeek, reminder2DayOfMonth,
                    "Custom Reminder", r2Message, -1L); // -1L or a habitId for this reminder
        } else {
            alarmScheduler.cancelAlarm(REMINDER_ID_CUSTOM_2);
        }


        // Save and Schedule/Cancel Reminder 3
        editor.putBoolean("reminder3Enabled", switchReminder3.isChecked());
        editor.putInt("reminder3Hour", reminder3Hour);
        editor.putInt("reminder3Minute", reminder3Minute);
        editor.putString("reminder3Cadence", reminder3Cadence);
        reminder3DayOfWeek = spinnerReminder3DayOfWeek.getSelectedItemPosition() + 1;
        editor.putInt("reminder3DayOfWeek", reminder3DayOfWeek);
        reminder3DayOfMonth = spinnerReminder3DayOfMonth.getSelectedItemPosition() + 1;
        editor.putInt("reminder3DayOfMonth", reminder3DayOfMonth);
        String r3Message = etReminder3Message.getText().toString().isEmpty() ? "Time to log your Habit!" : etReminder3Message.getText().toString();
        editor.putString("reminder3Message", r3Message);

        if (switchReminder3.isChecked() && reminder3Hour != -1) {
            scheduleCustomAlarm(REMINDER_ID_CUSTOM_3, reminder3Hour, reminder3Minute,
                    reminder3Cadence, reminder3DayOfWeek, reminder3DayOfMonth,
                    "Custom Reminder", r3Message, -1L);
        } else {
            alarmScheduler.cancelAlarm(REMINDER_ID_CUSTOM_3);
        }

        editor.apply();
        Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show();
    }

    private void scheduleCustomAlarm(int reminderId, int hour, int minute, String cadence,
                                     int dayOfWeek, int dayOfMonth, String title, String message, Long habitId) {
        switch (cadence.toLowerCase(Locale.ROOT)) {
            case "daily":
                alarmScheduler.scheduleDailyAlarm(reminderId, hour, minute, title, message, habitId);
                break;
            case "weekly":
                alarmScheduler.scheduleWeeklyAlarm(reminderId, dayOfWeek, hour, minute, title, message, habitId);
                break;
            case "monthly":
                alarmScheduler.scheduleMonthlyAlarm(reminderId, dayOfMonth, hour, minute, title, message, habitId);
                break;
        }
    }

    private void setupBottomNavigationView() {
        // You might want to set a selected item if this screen corresponds to one
        // For example, if you have a "profile" or "settings" item in your menu:
        // bottomNavigationView.setSelectedItemId(R.id.navigation_profile); // <<-- YOUR ITEM ID HERE

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            // IMPORTANT: Replace with your actual Activity classes and Menu Item IDs
            if (itemId == R.id.navigation_home) { // From bottom_navigation_menu.xml
                startActivity(new Intent(RemindandPIActivity.this, HomeActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                // finish(); // Optional: finish if you don't want RemindPIActivity in backstack for this nav
                return true;
            } else if (itemId == R.id.navigation_record_data) { // From bottom_navigation_menu.xml
                startActivity(new Intent(RemindandPIActivity.this, AddDataActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            } else if (itemId == R.id.navigation_add_habit) { // From bottom_navigation_menu.xml
                startActivity(new Intent(RemindandPIActivity.this, AddHabitActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            // Add other cases for your bottom navigation items
            // If this page itself is a destination in bottom nav, you might just return true
            // and ensure it's selected (e.g., if R.id.navigation_profile == itemId)
            Log.d(TAG, "Bottom Nav item selected: " + item.getTitle());
            return false; // Return false if item is not handled or you want default behavior
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle Toolbar back button
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // Or finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Example: if you have a 'profile' or 'settings' item for this page in bottom nav
        // Make sure the correct item is selected in the BottomNavigationView
        // if (bottomNavigationView.getSelectedItemId() != R.id.navigation_profile) { // <<-- YOUR ITEM ID
        //    bottomNavigationView.setSelectedItemId(R.id.navigation_profile);      // <<-- YOUR ITEM ID
        // }
    }
}
