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
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.nitish.typewriterview.TypeWriterView;

public class TrainingActivity2 extends AppCompatActivity {

    private Button activityTwoNextButton;
    private DrawerLayout drawerLayoutTrain2;
    private NavigationView navigationViewTrain2;
    private Toolbar toolbarTrain2;
    private TypeWriterView typeWriterView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train_2);

        toolbarTrain2 = findViewById(R.id.toolbar_train2);
        setSupportActionBar(toolbarTrain2);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tutorial - Step 2");
        }

        drawerLayoutTrain2 = findViewById(R.id.drawer_layout_train2);
        navigationViewTrain2 = findViewById(R.id.nav_view_train2);

        if (toolbarTrain2 != null && drawerLayoutTrain2 != null) {
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayoutTrain2, toolbarTrain2, R.string.nav_open, R.string.nav_close);
            if (toggle.getDrawerArrowDrawable() != null) {
                toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            }
            drawerLayoutTrain2.addDrawerListener(toggle);
            toggle.syncState();
        }

        if (navigationViewTrain2 != null) {
            navigationViewTrain2.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.nav_home) {
                    intent = new Intent(TrainingActivity2.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finishAffinity();
                } else if (itemId == R.id.nav_tutorial) {
                    intent = new Intent(TrainingActivity2.this, TrainingActivity1.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                } else if (itemId == R.id.nav_halo_chat) {
                    intent = new Intent(getApplicationContext(), AIConvActivity.class);
                } else if (itemId == R.id.nav_add_score) {
                    intent = new Intent(getApplicationContext(), AddDataActivity.class);
                } else if (itemId == R.id.nav_add_habit) {
                    intent = new Intent(getApplicationContext(), AddHabitActivity.class);
                } else if (itemId == R.id.nav_reminders_pi) {
                    intent = new Intent(getApplicationContext(), RemindandPIActivity.class);
                } else if (itemId == R.id.nav_edit_data) {
                    intent = new Intent(getApplicationContext(), EditDataActivity.class);
                }

                if (intent != null && itemId != R.id.nav_home) {
                    startActivity(intent);
                }

                if (drawerLayoutTrain2 != null) {
                    drawerLayoutTrain2.closeDrawer(GravityCompat.START);
                }
                return true;
            });
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutTrain2 != null && drawerLayoutTrain2.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutTrain2.closeDrawer(GravityCompat.START);
                } else {
                    // Intent intent = new Intent(TrainingActivity2.this, TrainingActivity1.class);
                    // intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    // startActivity(intent);
                    finish();
                }
            }
        });

        typeWriterView = findViewById(R.id.training_2_typeWriter);
        if (typeWriterView != null) {
            typeWriterView.setCharacterDelay(10);
            typeWriterView.animateText(getResources().getString(R.string.halo_jc_tutorial));
        }

        activityTwoNextButton = findViewById(R.id.activityTrain2NxtBtn);
        if (activityTwoNextButton != null) {
            activityTwoNextButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(TrainingActivity2.this, TrainingActivity3.class);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayoutTrain2 != null) {
                if (drawerLayoutTrain2.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutTrain2.closeDrawer(GravityCompat.START);
                } else {
                    drawerLayoutTrain2.openDrawer(GravityCompat.START);
                }
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }
}
