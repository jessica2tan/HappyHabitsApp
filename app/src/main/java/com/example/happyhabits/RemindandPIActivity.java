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

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RemindandPIActivity extends AppCompatActivity {

    private static final String TAG = "RemindandPIActivity";
    private static final String PREFS_NAME = "ProfilePrefs";
    private static final String DATE_FORMAT_STRING = "yyyy-MM-dd";

    private TextInputEditText etName, etBirthdate, etAboutMe;
    private Calendar birthdateCalendar;
    private Button btnSaveProfile;
    private SharedPreferences sharedPreferences;

    private DrawerLayout drawerLayoutPi;
    private NavigationView navigationViewPi;
    private Toolbar toolbar;
    private ActionBarDrawerToggle drawerToggle;

    private BottomAppBar bottomAppBarPi;
    private BottomNavigationView bottomNavViewInBarPi;
    private FloatingActionButton fabHomePi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remindandpi);

        toolbar = findViewById(R.id.toolbar_remind_pi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Personal Info");
        }

        drawerLayoutPi = findViewById(R.id.drawer_layout_remind_pi);
        navigationViewPi = findViewById(R.id.nav_view_remind_pi);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutPi,
                toolbar,
                R.string.nav_open,
                R.string.nav_close
        );
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
        drawerLayoutPi.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        setupDrawerContent(navigationViewPi);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        birthdateCalendar = Calendar.getInstance();

        initializeViews();
        loadPreferences();
        setupListeners();
        setupBottomAppBarAndFab();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutPi.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutPi.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etBirthdate = findViewById(R.id.etBirthdate);
        etAboutMe = findViewById(R.id.etAboutMe);
        btnSaveProfile = findViewById(R.id.btnSaveRemindersPI);

        bottomAppBarPi = findViewById(R.id.bottom_app_bar_remind_pi);
        bottomNavViewInBarPi = findViewById(R.id.bottom_navigation_view_in_bar_remind_pi);
        fabHomePi = findViewById(R.id.fab_home_remind_pi);
    }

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

        if (birthdateCalendar.getTimeInMillis() != 0 && !TextUtils.isEmpty(etBirthdate.getText())) {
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
        if (birthdateCalendar.getTimeInMillis() != 0 && !TextUtils.isEmpty(etBirthdate.getText())) {
            initialCalendar = (Calendar) birthdateCalendar.clone();
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int reasonableStartYear = currentYear - 25;
        if (birthdateCalendar.isSet(Calendar.YEAR) && birthdateCalendar.get(Calendar.YEAR) < currentYear - 1 ) {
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
        datePickerDialog.updateDate(reasonableStartYear, initialCalendar.get(Calendar.MONTH), initialCalendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateBirthdateLabelInView() {
        if (birthdateCalendar.getTimeInMillis() != 0) {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
            etBirthdate.setText(sdf.format(birthdateCalendar.getTime()));
        } else {
            etBirthdate.setText("");
        }
    }

    private boolean validateAndSetBirthdate(String dateString) {
        if (TextUtils.isEmpty(dateString)) {
            etBirthdate.setError(null);
            birthdateCalendar.setTimeInMillis(0);
            return true;
        }

        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_STRING, Locale.US);
        sdf.setLenient(false);

        try {
            java.util.Date parsedDate = sdf.parse(dateString);
            if (parsedDate != null) {
                if (parsedDate.after(new java.util.Date())) {
                    etBirthdate.setError("Birthdate cannot be in the future.");
                    birthdateCalendar.setTimeInMillis(0);
                    return false;
                }
                birthdateCalendar.setTime(parsedDate);
                etBirthdate.setError(null);
                return true;
            }
        } catch (ParseException e) {
            etBirthdate.setError("Invalid date (YYYY-MM-DD)");
            birthdateCalendar.setTimeInMillis(0);
            return false;
        }
        return false;
    }

    private void loadPreferences() {
        etName.setText(sharedPreferences.getString("userName", ""));

        String savedBirthdateStr = sharedPreferences.getString("userBirthdate", "");
        if (!TextUtils.isEmpty(savedBirthdateStr)) {
            if (validateAndSetBirthdate(savedBirthdateStr)) {
                updateBirthdateLabelInView();
            } else {
                etBirthdate.setText("");
                birthdateCalendar.setTimeInMillis(0);
            }
        } else {
            etBirthdate.setText("");
            birthdateCalendar.setTimeInMillis(0);
        }
        etAboutMe.setText(sharedPreferences.getString("userAboutMe", ""));
    }

    private void setupBottomAppBarAndFab() {
        if (fabHomePi != null) {
            fabHomePi.setOnClickListener(v -> {
                Intent intent = new Intent(RemindandPIActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (bottomNavViewInBarPi != null) {
            bottomNavViewInBarPi.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.navigation_record_data) {
                    intent = new Intent(RemindandPIActivity.this, AddDataActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                } else if (itemId == R.id.navigation_add_habit) {
                    intent = new Intent(RemindandPIActivity.this, AddHabitActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                } else if (itemId == R.id.navigation_home) {
                      intent = new Intent(RemindandPIActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    finish();
                }


                if (intent != null) {
                    startActivity(intent);
                    return true;
                }
                return false;
            });

            if (this instanceof RemindandPIActivity) {
            }
        }
    }


    private void setupDrawerContent(NavigationView navigationView) {
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(
                    menuItem -> {
                        selectDrawerItem(menuItem);
                        return true;
                    });
        }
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
        } else if (itemId == R.id.nav_reminders_pi) {
            // Already on this screen, do nothing or just close drawer
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
            if (finishCurrent) {
                finish();
            }
        }
        if (drawerLayoutPi != null) {
            drawerLayoutPi.closeDrawers();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (drawerToggle != null) {
            drawerToggle.syncState();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // If you had a specific "Profile" or "Reminders" icon in the bottom nav,
        // you would select it here to ensure it's highlighted when returning to this screen.
        // Example:
        // if (bottomNavViewInBarPi != null && bottomNavViewInBarPi.getMenu().findItem(R.id.navigation_profile) != null) {
        //     bottomNavViewInBarPi.setSelectedItemId(R.id.navigation_profile);
        // }
    }
}
