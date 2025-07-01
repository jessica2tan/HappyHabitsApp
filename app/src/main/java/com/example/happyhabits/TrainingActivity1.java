package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class TrainingActivity1 extends AppCompatActivity {
    private Button activityOneNextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_train_1);

        activityOneNextButton = findViewById(R.id.activityTrain1lNextBtn);

        activityOneNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TrainingActivity1.this, TrainingActivity2.class);
                startActivity(intent);
            }
        });
    }
}
