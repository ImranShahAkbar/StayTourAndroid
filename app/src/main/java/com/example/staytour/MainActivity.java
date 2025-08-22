package com.example.staytour;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Directly open login screen
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}
