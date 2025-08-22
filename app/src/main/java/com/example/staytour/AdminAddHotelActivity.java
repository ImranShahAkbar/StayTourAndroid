package com.example.staytour;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AdminAddHotelActivity extends AppCompatActivity {

    EditText nameInput, ratingInput, priceInput;
    Spinner imageSpinner;
    Button saveBtn;
    DBHelper dbHelper;

    int[] images = {
            R.drawable.hotel_paradise,
            R.drawable.ocean_view_inn,
            R.drawable.mountain_retreat
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_hotel);

        nameInput = findViewById(R.id.hotelNameInput);
        ratingInput = findViewById(R.id.hotelRatingInput);
        priceInput = findViewById(R.id.hotelPriceInput);
        imageSpinner = findViewById(R.id.imageSpinner);
        saveBtn = findViewById(R.id.saveHotelButton);

        dbHelper = new DBHelper(this);

        String[] imageNames = {"Paradise", "Ocean View", "Mountain"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, imageNames);
        imageSpinner.setAdapter(spinnerAdapter);

        saveBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString();
            String rating = ratingInput.getText().toString();
            String price = priceInput.getText().toString();
            int image = images[imageSpinner.getSelectedItemPosition()];

            boolean saved = dbHelper.insertHotel(name, rating, price, image);
            Toast.makeText(this, saved ? "Hotel Saved!" : "Failed", Toast.LENGTH_SHORT).show();
            if (saved) finish();
        });
    }
}
