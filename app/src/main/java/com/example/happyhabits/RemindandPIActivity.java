package com.example.happyhabits;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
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
import androidx.appcompat.widget.Toolbar;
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
    private static final String DATE_FORMAT_STRING = "yyyy-MM-dd"; // Define for consistency

    // Reminder IDs
    private static final int REMINDER_ID_HAPPY_LIFE_TRACKER = 1001;
    private static final int REMINDER_ID_CUSTOM_2 = 1002;
    private static final int REMINDER_ID_CUSTOM_3 = 1003;

    // Personal Info
    private TextInputEditText etName, etBirthdate, etAboutMe;
    private Calendar birthdateCalendar; // This will hold the successfully parsed/selected birthdate

    // Reminder 1
    private SwitchMaterial switchReminder1;
    private TextView tvReminder1Time;
    private int reminder1Hour = 18, reminder1Minute = 0;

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
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profile & Reminders");
        }

        alarmScheduler = new HabitAlarmScheduler(this);
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        birthdateCalendar = Calendar.getInstance(); // Initialize, will be updated from prefs or picker

        initializeViews();
        loadPreferences(); // Load preferences before setting up listeners that might depend on them
        setupListeners();
        setupBottomNavigationView();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etBirthdate = findViewById(R.id.etBirthdate);
        etAboutMe = findViewById(R.id.etAboutMe);

        switchReminder1 = findViewById(R.id.switchReminder1);
        tvReminder1Time = findViewById(R.id.tvReminder1Time);

        switchReminder2 = findViewById(R.id.switchReminder2);
        layoutReminder2Controls = findViewById(R.id.layoutReminder2Controls);
        tvReminder2Time = findViewById(R.id.tvReminder2Time);
        spinnerReminder2Cadence = findViewById(R.id.spinnerReminder2Cadence);
        spinnerReminder2DayOfWeek = findViewById(R.id.spinnerReminder2DayOfWeek);
        spinnerReminder2DayOfMonth = findViewById(R.id.spinnerReminder2DayOfMonth);
        etReminder2Message = findViewById(R.id.etReminder2Message);
        populateDayOfMonthSpinner(spinnerReminder2DayOfMonth);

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
        // Birthdate Field Listeners
        etBirthdate.setOnClickListener(v -> showBirthdatePickerDialog());
        etBirthdate.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) { // Validate when focus is lost
                validateAndSetBirthdate(etBirthdate.getText().toString());
            }
        });


        // Reminder 1 Listeners
        switchReminder1.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Can add logic here if needed, e.g., disable time text view if not checked
        });
        tvReminder1Time.setOnClickListener(v -> {
            if (switchReminder1.isChecked()) {
                showTimePickerDialog(REMINDER_ID_HAPPY_LIFE_TRACKER, reminder1Hour, reminder1Minute);
            }
        });

        // Reminder 2 Listeners
        setupCustomReminderListeners(REMINDER_ID_CUSTOM_2, switchReminder2, layoutReminder2Controls, tvReminder2Time,
                spinnerReminder2Cadence, spinnerReminder2DayOfWeek, spinnerReminder2DayOfMonth);

        // Reminder 3 Listeners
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
                if (reminderId == REMINDER_ID_CUSTOM_2) {
                    reminder2Hour = -1; reminder2Minute = -1; updateTextViewTime(timeTextView, -1, -1);
                } else if (reminderId == REMINDER_ID_CUSTOM_3) {
                    reminder3Hour = -1; reminder3Minute = -1; updateTextViewTime(timeTextView, -1, -1);
                }
            }
        });

        timeTextView.setOnClickListener(v -> {
            if (switchControl.isChecked()) {
                int currentHour, currentMinute;
                if (reminderId == REMINDER_ID_CUSTOM_2 && reminder2Hour != -1) {
                    currentHour = reminder2Hour; currentMinute = reminder2Minute;
                } else if (reminderId == REMINDER_ID_CUSTOM_3 && reminder3Hour != -1) {
                    currentHour = reminder3Hour; currentMinute = reminder3Minute;
                } else {
                    Calendar cal = Calendar.getInstance();
                    currentHour = cal.get(Calendar.HOUR_OF_DAY);
                    currentMinute = cal.get(Calendar.MINUTE);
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

    // --- Birthdate Handling ---
    private void showBirthdatePickerDialog() {
        // Use the current date in birthdateCalendar if valid, otherwise current system date
        Calendar initialCalendar = Calendar.getInstance();
        if (birthdateCalendar.getTimeInMillis() != 0 && !etBirthdate.getText().toString().isEmpty()) {
            initialCalendar = (Calendar) birthdateCalendar.clone();
        }


        // Set a reasonable default starting year for the picker (e.g., 25 years ago)
        int reasonableStartYear = initialCalendar.get(Calendar.YEAR) - 25;
        // If birthdateCalendar has a valid year, use that instead of the default 25 years ago,
        // but ensure it's not the default "today" if nothing was set.
        if (birthdateCalendar.isSet(Calendar.YEAR) && birthdateCalendar.get(Calendar.YEAR) < Calendar.getInstance().get(Calendar.YEAR) -1 ) {
            reasonableStartYear = birthdateCalendar.get(Calendar.YEAR);
        }


        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            birthdateCalendar.set(Calendar.YEAR, year);
            birthdateCalendar.set(Calendar.MONTH, month);
            birthdateCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateBirthdateLabelInView();
            etBirthdate.setError(null); // Clear error if successfully set by picker
        };

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, dateSetListener,
                initialCalendar.get(Calendar.YEAR), // Use the year from initialCalendar
                initialCalendar.get(Calendar.MONTH),
                initialCalendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // Cannot select future date
        // Update the datePicker to the reasonableStartYear if it's different from initialCalendar's year
        // This ensures the year view starts at a more relevant point.
        datePickerDialog.updateDate(reasonableStartYear, initialCalendar.get(Calendar.MONTH), initialCalendar.get(Calendar.DAY_OF_MONTH));


        datePickerDialog.show();
    }

    private void updateBirthdateLabelInView() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
        etBirthdate.setText(sdf.format(birthdateCalendar.getTime()));
    }

    private boolean validateAndSetBirthdate(String dateString) {
        if (TextUtils.isEmpty(dateString)) {
            // birthdateCalendar.clear(); // Or set to a default/invalid state if needed
            // etBirthdate.setText(""); // Already empty
            etBirthdate.setError(null); // Clear error if user deleted text
            return true; // Consider empty as valid or handle as needed
        }

        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
        sdf.setLenient(false); // Strict parsing

        try {
            java.util.Date parsedDate = sdf.parse(dateString);
            if (parsedDate != null) {
                if (parsedDate.after(new java.util.Date())) { // Check if date is in the future
                    etBirthdate.setError("Birthdate cannot be in the future.");
                    return false;
                }
                birthdateCalendar.setTime(parsedDate);
                // Re-format to ensure consistency if user typed e.g. 2023-1-1
                etBirthdate.setText(sdf.format(parsedDate));
                etBirthdate.setError(null); // Clear any previous error
                return true;
            } else {
                etBirthdate.setError("Invalid date format. Use " + DATE_FORMAT_STRING);
                return false;
            }
        } catch (ParseException e) {
            etBirthdate.setError("Invalid date format. Use " + DATE_FORMAT_STRING);
            return false;
        }
    }
    // --- End Birthdate Handling ---


    private void showTimePickerDialog(final int reminderId, int initialHour, int initialMinute) {
        TimePickerDialog.OnTimeSetListener timeSetListener = (view, hourOfDay, minute) -> {
            String timeString = formatTime(hourOfDay, minute);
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
        new TimePickerDialog(this, timeSetListener, initialHour, initialMinute, false).show(); // false for AM/PM
    }

    private String formatTime(int hourOfDay, int minute) {
        return String.format(Locale.getDefault(), "%02d:%02d %s",
                (hourOfDay == 0 || hourOfDay == 12) ? 12 : hourOfDay % 12,
                minute,
                hourOfDay < 12 ? "AM" : "PM");
    }


    private void loadPreferences() {
        etName.setText(sharedPreferences.getString("userName", ""));

        String savedBirthdateStr = sharedPreferences.getString("userBirthdate", "");
        if (!savedBirthdateStr.isEmpty()) {
            if (validateAndSetBirthdate(savedBirthdateStr)) { // Validate and also sets birthdateCalendar
                updateBirthdateLabelInView(); // Ensure view is updated if validation passed
            } else {
                // Handle case where saved birthdate is invalid - maybe log or clear it
                Log.w(TAG, "Loaded invalid birthdate from preferences: " + savedBirthdateStr);
                etBirthdate.setText(""); // Clear the field
            }
        } else {
            birthdateCalendar.setTimeInMillis(0); // Explicitly clear if no saved date
        }

        etAboutMe.setText(sharedPreferences.getString("userAboutMe", ""));

        // Reminder 1
        switchReminder1.setChecked(sharedPreferences.getBoolean("reminder1Enabled", true));
        reminder1Hour = sharedPreferences.getInt("reminder1Hour", 18);
        reminder1Minute = sharedPreferences.getInt("reminder1Minute", 0);
        tvReminder1Time.setText(formatTime(reminder1Hour, reminder1Minute));

        // Reminder 2
        switchReminder2.setChecked(sharedPreferences.getBoolean("reminder2Enabled", false));
        layoutReminder2Controls.setVisibility(switchReminder2.isChecked() ? View.VISIBLE : View.GONE);
        reminder2Hour = sharedPreferences.getInt("reminder2Hour", -1);
        reminder2Minute = sharedPreferences.getInt("reminder2Minute", -1);
        updateTextViewTime(tvReminder2Time, reminder2Hour, reminder2Minute);
        reminder2Cadence = sharedPreferences.getString("reminder2Cadence", "Daily");
        setSpinnerSelection(spinnerReminder2Cadence, getResources().getStringArray(R.array.reminder_cadence_options), reminder2Cadence);
        reminder2DayOfWeek = sharedPreferences.getInt("reminder2DayOfWeek", Calendar.SUNDAY);
        spinnerReminder2DayOfWeek.setSelection(Math.max(0, reminder2DayOfWeek - 1));
        reminder2DayOfMonth = sharedPreferences.getInt("reminder2DayOfMonth", 1);
        spinnerReminder2DayOfMonth.setSelection(Math.max(0, reminder2DayOfMonth - 1));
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
        spinnerReminder3DayOfWeek.setSelection(Math.max(0, reminder3DayOfWeek - 1));
        reminder3DayOfMonth = sharedPreferences.getInt("reminder3DayOfMonth", 1);
        spinnerReminder3DayOfMonth.setSelection(Math.max(0, reminder3DayOfMonth - 1));
        etReminder3Message.setText(sharedPreferences.getString("reminder3Message", "Time to log your Habit!"));
        updateReminderCadenceVisibility(reminder3Cadence, spinnerReminder3DayOfWeek, spinnerReminder3DayOfMonth);
    }

    private void updateTextViewTime(TextView textView, int hour, int minute) {
        if (hour != -1 && minute != -1) {
            textView.setText(formatTime(hour, minute));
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
        spinner.setSelection(0); // Default if not found
    }

    private void saveSettingsAndScheduleAlarms() {
        // Validate birthdate before saving
        String birthdateStr = etBirthdate.getText().toString();
        if (!TextUtils.isEmpty(birthdateStr) && !validateAndSetBirthdate(birthdateStr)) {
            Toast.makeText(this, "Please enter a valid birthdate.", Toast.LENGTH_LONG).show();
            etBirthdate.requestFocus(); // Request focus on the field with error
            return; // Stop saving if birthdate is invalid
        }


        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putString("userName", etName.getText().toString());
        // Save the validated and formatted birthdate string
        editor.putString("userBirthdate", etBirthdate.getText().toString());
        editor.putString("userAboutMe", etAboutMe.getText().toString());

        // Reminder 1
        editor.putBoolean("reminder1Enabled", switchReminder1.isChecked());
        editor.putInt("reminder1Hour", reminder1Hour);
        editor.putInt("reminder1Minute", reminder1Minute);
        if (switchReminder1.isChecked()) {
            alarmScheduler.scheduleDailyAlarm(REMINDER_ID_HAPPY_LIFE_TRACKER,
                    reminder1Hour, reminder1Minute,
                    "Happy Life Tracker", "Time to add data to your Happy Life Tracker Habit",
                    -1L);
        } else {
            alarmScheduler.cancelAlarm(REMINDER_ID_HAPPY_LIFE_TRACKER);
        }

        // Reminder 2
        editor.putBoolean("reminder2Enabled", switchReminder2.isChecked());
        editor.putInt("reminder2Hour", reminder2Hour);
        editor.putInt("reminder2Minute", reminder2Minute);
        editor.putString("reminder2Cadence", reminder2Cadence);
        reminder2DayOfWeek = spinnerReminder2DayOfWeek.getSelectedItemPosition() + 1;
        editor.putInt("reminder2DayOfWeek", reminder2DayOfWeek);
        reminder2DayOfMonth = spinnerReminder2DayOfMonth.getSelectedItemPosition() + 1;
        editor.putInt("reminder2DayOfMonth", reminder2DayOfMonth);
        String r2Message = TextUtils.isEmpty(etReminder2Message.getText()) ? "Time to log your Habit!" : etReminder2Message.getText().toString();
        editor.putString("reminder2Message", r2Message);
        if (switchReminder2.isChecked() && reminder2Hour != -1) {
            scheduleCustomAlarm(REMINDER_ID_CUSTOM_2, reminder2Hour, reminder2Minute,
                    reminder2Cadence, reminder2DayOfWeek, reminder2DayOfMonth,
                    "Custom Reminder", r2Message, -1L);
        } else {
            alarmScheduler.cancelAlarm(REMINDER_ID_CUSTOM_2);
        }

        // Reminder 3
        editor.putBoolean("reminder3Enabled", switchReminder3.isChecked());
        editor.putInt("reminder3Hour", reminder3Hour);
        editor.putInt("reminder3Minute", reminder3Minute);
        editor.putString("reminder3Cadence", reminder3Cadence);
        reminder3DayOfWeek = spinnerReminder3DayOfWeek.getSelectedItemPosition() + 1;
        editor.putInt("reminder3DayOfWeek", reminder3DayOfWeek);
        reminder3DayOfMonth = spinnerReminder3DayOfMonth.getSelectedItemPosition() + 1;
        editor.putInt("reminder3DayOfMonth", reminder3DayOfMonth);
        String r3Message = TextUtils.isEmpty(etReminder3Message.getText()) ? "Time to log your Habit!" : etReminder3Message.getText().toString();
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
        // Assuming no specific item needs to be "selected" on this screen initially,
        // unless it is a direct target of a bottom nav item.
        // If it is, for example, a "Profile" screen:
        // bottomNavigationView.setSelectedItemId(R.id.navigation_profile); // Replace with your ID

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            // Ensure you are using the correct IDs from your bottom_navigation_menu.xml
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(RemindandPIActivity.this, HomeActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
                // finish(); // Optional: if you want to remove this activity from back stack
                return true;
            } else if (itemId == R.id.navigation_record_data) {
                startActivity(new Intent(RemindandPIActivity.this, AddDataActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)); // Or CLEAR_TOP if appropriate
                return true;
            } else if (itemId == R.id.navigation_add_habit) {
                startActivity(new Intent(RemindandPIActivity.this, AddHabitActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)); // Or CLEAR_TOP
                return true;
            }
            // If RemindandPIActivity is itself a destination, for example, a "profile" tab:
            // else if (itemId == R.id.navigation_profile) { // (Your ID for this screen)
            //    return true; // Already on this screen
            // }
            Log.d(TAG, "Bottom Nav item selected: " + item.getTitle() + " (ID: " + itemId + ") - Not handled or current screen.");
            return false;
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Consider using NavController if using Jetpack Navigation component
            // For simple cases, onBackPressed() or finish() is fine.
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // If this screen is a destination in the bottom nav,
        // you might want to ensure its corresponding item is selected here.
        // For example, if it's the "profile" item:
        // if (bottomNavigationView.getSelectedItemId() != R.id.navigation_profile) {
        //     bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
        // }
    }
}
