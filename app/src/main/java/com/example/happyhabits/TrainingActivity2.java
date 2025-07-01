package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class TrainingActivity2 extends AppCompatActivity {

    private Button activityTwoNextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_train_2);

        activityTwoNextButton = findViewById(R.id.activityTrain2NxtBtn);

        activityTwoNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TrainingActivity2.this, TrainingActivity3.class);
                startActivity(intent);
            }
        });
    }
}