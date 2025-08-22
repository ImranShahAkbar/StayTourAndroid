package com.example.staytour;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class BookingFormActivity extends AppCompatActivity {

    EditText edtCustomerName, edtRoomType, edtGuestCount, edtDate, edtTime, edtEmail, edtPhone;
    TextView txtAmount;
    Button btnConfirm;

    DBHelper dbHelper;

    String hotelName = "";
    String hotelPrice = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtRoomType = findViewById(R.id.edtRoomType);
        edtGuestCount = findViewById(R.id.edtGuestCount);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        txtAmount = findViewById(R.id.txtAmount);
        btnConfirm = findViewById(R.id.btnConfirmBooking);

        dbHelper = new DBHelper(this);

        // Get intent data from HotelDetailsActivity
        hotelName = getIntent().getStringExtra("hotelName").trim().toLowerCase();
        hotelPrice = getIntent().getStringExtra("hotelPrice");

        txtAmount.setText("৳" + hotelPrice);

        btnConfirm.setOnClickListener(v -> {
            String customer = edtCustomerName.getText().toString().trim();
            String room = edtRoomType.getText().toString().trim();
            String guest = edtGuestCount.getText().toString().trim();
            String date = edtDate.getText().toString().trim();
            String time = edtTime.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String amount = hotelPrice;

            if (customer.isEmpty() || room.isEmpty() || guest.isEmpty() || date.isEmpty()
                    || time.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.insertBooking(hotelName, customer, room, guest, date, time, email, phone, amount);
            if (success) {
                Toast.makeText(this, "Booking submitted successfully!", Toast.LENGTH_LONG).show();
                finish(); // Close and return to previous screen
            } else {
                Toast.makeText(this, "Failed to submit booking.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
