package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.nitish.typewriterview.TypeWriterView;

public class TrainingActivity1 extends AppCompatActivity {
    private Button activityOneNextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train_1);

        TypeWriterView typeWriterView = findViewById(R.id.training_1_typeWriter);
        typeWriterView.setCharacterDelay(10);
        typeWriterView.animateText(getResources().getString(R.string.halo_intro_tutorial));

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
