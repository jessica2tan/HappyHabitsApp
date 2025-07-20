package com.example.happyhabits;

import android.content.Intent; // Import Intent
import android.os.Bundle;
import android.view.View;      // Import View
import android.widget.Button;   // Import Button

import androidx.appcompat.app.AppCompatActivity;

import com.nitish.typewriterview.TypeWriterView;

public class TrainingActivity3 extends AppCompatActivity {

    private Button nextButton; // Declare the button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train_3);

        TypeWriterView typeWriterView = findViewById(R.id.training_3_typeWriter);
        typeWriterView.setCharacterDelay(10);
        typeWriterView.animateText(getResources().getString(R.string.halo_add_habit_tutorial));

        nextButton = findViewById(R.id.activityTrain3NxtBtn);

        if (nextButton != null) {
            nextButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(TrainingActivity3.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                }
            });
        }
    }
}