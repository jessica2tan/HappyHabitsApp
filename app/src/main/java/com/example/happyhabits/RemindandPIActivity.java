package com.example.happyhabits;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RemindandPIActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final String PREFS_NAME = "ProfilePrefs";
    private static final String DATE_FORMAT_STRING = "yyyy-MM-dd";

    // Personal Info
    private TextInputEditText etName, etBirthdate, etAboutMe;
    private Calendar birthdateCalendar;

    private Button btnSaveProfile;
    private SharedPreferences sharedPreferences;
    private BottomNavigationView bottomNavigationView;

    // --- Drawer Variables ---
    private DrawerLayout drawerLayoutPi;
    private NavigationView navigationViewPi;
    private ActionBarDrawerToggle drawerToggle;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remindandpi);

        toolbar = findViewById(R.id.toolbar_remind_pi);
        setSupportActionBar(toolbar);

        drawerLayoutPi = findViewById(R.id.drawer_pi);
        navigationViewPi = findViewById(R.id.nav_view_pi);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutPi,
                toolbar,
                R.string.nav_open,
                R.string.nav_close
        );
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profile");
        }
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, android.R.color.white));


        drawerLayoutPi.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        setupDrawerContent(navigationViewPi);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        birthdateCalendar = Calendar.getInstance();

        initializeViews();
        loadPreferences();
        setupListeners();
        setupBottomNavigationView();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etBirthdate = findViewById(R.id.etBirthdate);
        etAboutMe = findViewById(R.id.etAboutMe);
        btnSaveProfile = findViewById(R.id.btnSaveRemindersPI);
        bottomNavigationView = findViewById(R.id.bottom_navigation_remind_pi);
    }

    // Removed populateDayOfMonthSpinner method

    private void setupListeners() {
        etBirthdate.setOnClickListener(v -> showBirthdatePickerDialog());
        etBirthdate.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateAndSetBirthdate(etBirthdate.getText().toString());
            }
        });

        btnSaveProfile.setOnClickListener(v -> saveProfileData());
    }

    private void saveProfileData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("userName", etName.getText().toString().trim());

        if (birthdateCalendar.getTimeInMillis() != 0 && !etBirthdate.getText().toString().isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
            editor.putString("userBirthdate", sdf.format(birthdateCalendar.getTime()));
        } else {
            editor.remove("userBirthdate");
        }
        editor.putString("userAboutMe", etAboutMe.getText().toString().trim());

        editor.apply();
        Toast.makeText(this, "Profile settings saved!", Toast.LENGTH_SHORT).show();
    }


    private void showBirthdatePickerDialog() {
        Calendar initialCalendar = Calendar.getInstance();
        if (birthdateCalendar.getTimeInMillis() != 0 && !etBirthdate.getText().toString().isEmpty()) {
            initialCalendar = (Calendar) birthdateCalendar.clone();
        }

        int reasonableStartYear = initialCalendar.get(Calendar.YEAR) - 25;
        if (birthdateCalendar.isSet(Calendar.YEAR) && birthdateCalendar.get(Calendar.YEAR) < Calendar.getInstance().get(Calendar.YEAR) - 1 ) {
            reasonableStartYear = birthdateCalendar.get(Calendar.YEAR);
        }

        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            birthdateCalendar.set(Calendar.YEAR, year);
            birthdateCalendar.set(Calendar.MONTH, month);
            birthdateCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateBirthdateLabelInView();
            etBirthdate.setError(null);
        };

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, dateSetListener,
                initialCalendar.get(Calendar.YEAR),
                initialCalendar.get(Calendar.MONTH),
                initialCalendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        // Set initial display date without enforcing it as a selection yet
        datePickerDialog.updateDate(reasonableStartYear, initialCalendar.get(Calendar.MONTH), initialCalendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateBirthdateLabelInView() {
        if (birthdateCalendar.getTimeInMillis() != 0) { // Only update if a valid date is set
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
            etBirthdate.setText(sdf.format(birthdateCalendar.getTime()));
        } else {
            etBirthdate.setText(""); // Clear if no valid date
        }
    }

    private boolean validateAndSetBirthdate(String dateString) {
        if (TextUtils.isEmpty(dateString)) {
            etBirthdate.setError(null);
            birthdateCalendar.setTimeInMillis(0);
            return true; // Empty is valid (means not set)
        }

        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
        sdf.setLenient(false);

        try {
            java.util.Date parsedDate = sdf.parse(dateString);
            if (parsedDate != null) {
                if (parsedDate.after(new java.util.Date())) {
                    etBirthdate.setError("Birthdate cannot be in the future.");
                    birthdateCalendar.setTimeInMillis(0); // Reset if invalid
                    return false;
                }
                birthdateCalendar.setTime(parsedDate);
                etBirthdate.setError(null);
                return true;
            }
        } catch (ParseException e) {
            etBirthdate.setError("Invalid date (YYYY-MM-DD)");
            birthdateCalendar.setTimeInMillis(0); // Reset if invalid
            return false;
        }
        return false; // Should not be reached if logic above is correct
    }

    // Removed formatTime method
    // Removed updateTextViewTime method
    // Removed setSpinnerSelection method

    private void loadPreferences() {
        etName.setText(sharedPreferences.getString("userName", ""));

        String savedBirthdateStr = sharedPreferences.getString("userBirthdate", "");
        if (!savedBirthdateStr.isEmpty()) {
            if (validateAndSetBirthdate(savedBirthdateStr)) {
                updateBirthdateLabelInView();
            } else {
                Log.w(TAG, "Loaded invalid birthdate from preferences: " + savedBirthdateStr);
                etBirthdate.setText("");
                birthdateCalendar.setTimeInMillis(0);
            }
        } else {
            etBirthdate.setText("");
            birthdateCalendar.setTimeInMillis(0);
        }
        etAboutMe.setText(sharedPreferences.getString("userAboutMe", ""));
    }


    private void setupBottomNavigationView() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(RemindandPIActivity.this, HomeActivity.class) // Or ProfileActivity.this
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
                finish();
                return true;
            } else if (itemId == R.id.navigation_record_data) {
                startActivity(new Intent(RemindandPIActivity.this, AddDataActivity.class) // Or ProfileActivity.this
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            } else if (itemId == R.id.navigation_add_habit) {
                startActivity(new Intent(RemindandPIActivity.this, AddHabitActivity.class) // Or ProfileActivity.this
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            Log.d(TAG, "Bottom Nav item selected: " + item.getTitle() + " (ID: " + itemId + ") - Not handled or current screen.");
            return false;
        });
        // No default selection or specific one for this screen unless you have a "profile" item
        // bottomNavigationView.setSelectedItemId(0);
        // If you have a "Profile" icon in bottom nav, select it:
        // bottomNavigationView.setSelectedItemId(R.id.navigation_profile); // Assuming you have such an ID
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
        boolean finishCurrent = false;

        if (itemId == R.id.nav_home) {
            intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            finishCurrent = true;
        } else if (itemId == R.id.nav_tutorial) {
            intent = new Intent(this, TrainingActivity1.class);
        } else if (itemId == R.id.nav_halo_chat) {
            intent = new Intent(this, AIConvActivity.class);
        } else if (itemId == R.id.nav_add_score) {
            intent = new Intent(this, AddDataActivity.class);
        } else if (itemId == R.id.nav_add_habit) {
            intent = new Intent(this, AddHabitActivity.class);
        } else if (itemId == R.id.nav_reminders_pi) { // Consider renaming this ID in menu.xml to nav_profile
            Log.d(TAG, "Drawer: Profile selected (already here).");
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
            if (finishCurrent) {
                finish();
            }
        }
        drawerLayoutPi.closeDrawers();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayoutPi.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutPi.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // If you add a "Profile" item to your bottom navigation, select it here.
        // Example: if R.id.navigation_profile is the ID for a profile tab:
        // bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        drawerToggle.syncState();
    }
}
