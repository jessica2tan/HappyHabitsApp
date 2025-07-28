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

public class TrainingActivity1 extends AppCompatActivity {

    private Button activityOneNextButton;
    private DrawerLayout drawerLayoutTrain1;
    private NavigationView navigationViewTrain1;
    private Toolbar toolbarTrain1;
    private TypeWriterView typeWriterView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train_1);

        toolbarTrain1 = findViewById(R.id.toolbar_train1);
        setSupportActionBar(toolbarTrain1);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tutorial - Step 1");
        }

        drawerLayoutTrain1 = findViewById(R.id.drawer_layout_train1);
        navigationViewTrain1 = findViewById(R.id.nav_view_train1);

        if (toolbarTrain1 != null && drawerLayoutTrain1 != null) {
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayoutTrain1, toolbarTrain1, R.string.nav_open, R.string.nav_close);
            if (toggle.getDrawerArrowDrawable() != null) {
                toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            }
            drawerLayoutTrain1.addDrawerListener(toggle);
            toggle.syncState();
        }

        if (navigationViewTrain1 != null) {
            navigationViewTrain1.setNavigationItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.nav_home) {
                    intent = new Intent(TrainingActivity1.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finishAffinity();
                } else if (itemId == R.id.nav_tutorial) {
                    // Already in here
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
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                }

                if (drawerLayoutTrain1 != null) {
                    drawerLayoutTrain1.closeDrawer(GravityCompat.START);
                }
                return true;
            });
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutTrain1 != null && drawerLayoutTrain1.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutTrain1.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        typeWriterView = findViewById(R.id.training_1_typeWriter);
        if (typeWriterView != null) {
            typeWriterView.setCharacterDelay(10);
            typeWriterView.animateText(getResources().getString(R.string.halo_intro_tutorial));
        }

        activityOneNextButton = findViewById(R.id.activityTrain1lNextBtn);
        if (activityOneNextButton != null) {
            activityOneNextButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(TrainingActivity1.this, TrainingActivity2.class);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayoutTrain1 != null) {
                if (drawerLayoutTrain1.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutTrain1.closeDrawer(GravityCompat.START);
                } else {
                    drawerLayoutTrain1.openDrawer(GravityCompat.START);
                }
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }
}
