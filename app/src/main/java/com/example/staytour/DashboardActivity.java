package com.example.staytour;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    Button hotelListButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard); // Links to your updated layout

        // Initialize views
        hotelListButton = findViewById(R.id.hotelListButton);

        // Set up button click
        hotelListButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HotelListActivity.class);
            startActivity(intent);
        });
    }
}
