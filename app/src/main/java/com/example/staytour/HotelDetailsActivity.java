package com.example.staytour;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class HotelDetailsActivity extends AppCompatActivity {

    TextView nameText, ratingText, priceText;
    ImageView imageView;
    Button confirmBookingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_details);

        nameText = findViewById(R.id.hotelDetailName);
        ratingText = findViewById(R.id.hotelDetailRating);
        priceText = findViewById(R.id.hotelDetailPrice);
        imageView = findViewById(R.id.hotelDetailImage);
        confirmBookingButton = findViewById(R.id.confirmBookingButton);

        // Retrieve hotel info from intent
        String name = getIntent().getStringExtra("name");
        String rating = getIntent().getStringExtra("rating");
        String price = getIntent().getStringExtra("price");
        int image = getIntent().getIntExtra("image", R.drawable.baseline_hotel_24);

        nameText.setText(name);
        ratingText.setText("Rating: " + rating);
        priceText.setText("Price: ৳" + price + "/night");
        imageView.setImageResource(image);

        // Normalize hotel name for lookup
        String normalizedName = name.trim().toLowerCase();

        DBHelper dbHelper = new DBHelper(this);
        boolean isBooked = dbHelper.getAvailability(normalizedName) == 0;

        if (isBooked) {
            confirmBookingButton.setEnabled(false);
            confirmBookingButton.setText("Unavailable");
            confirmBookingButton.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            confirmBookingButton.setEnabled(true);
            confirmBookingButton.setText("Confirm Booking");
            confirmBookingButton.setBackgroundColor(getResources().getColor(android.R.color.holo_green_dark));

            confirmBookingButton.setOnClickListener(v -> {
                Intent intent = new Intent(HotelDetailsActivity.this, BookingFormActivity.class);
                intent.putExtra("hotelName", normalizedName); // Normalized name
                intent.putExtra("hotelPrice", price); // Pass the price only
                startActivity(intent);
            });
        }
    }
}
