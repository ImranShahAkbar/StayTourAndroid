//package com.example.staytour;
//
//import android.os.Bundle;
//import android.view.View;
//import android.widget.*;
//import androidx.appcompat.app.AppCompatActivity;
//
//public class BookingSuccessActivity extends AppCompatActivity {
//
//    EditText hotelNameEditText, priceEditText;
//    Spinner paymentMethodSpinner;
//    Button saveBtn, updateBtn, deleteBtn;
//    TextView bookingDisplayText;
//    DBHelper dbHelper;
//
//    String selectedPayment;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_booking_success);
//
//        hotelNameEditText = findViewById(R.id.bookingHotelName);
//        priceEditText = findViewById(R.id.bookingPrice);
//        paymentMethodSpinner = findViewById(R.id.paymentMethodSpinner);
//        saveBtn = findViewById(R.id.saveBookingBtn);
//        updateBtn = findViewById(R.id.updateBookingBtn);
//        deleteBtn = findViewById(R.id.deleteBookingBtn);
//        bookingDisplayText = findViewById(R.id.bookingDisplayText);
//        dbHelper = new DBHelper(this);
//
//        // Get data from intent
//        String hotelName = getIntent().getStringExtra("hotelName");
//        hotelNameEditText.setText(hotelName);
//
//        // Set up spinner
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                android.R.layout.simple_spinner_item,
//                new String[]{"Cash", "bKash", "Nagad", "Rocket"});
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        paymentMethodSpinner.setAdapter(adapter);
//
//        paymentMethodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                selectedPayment = parent.getItemAtPosition(position).toString();
//            }
//            @Override public void onNothingSelected(AdapterView<?> parent) {}
//        });
//
//        // Save Booking
//        saveBtn.setOnClickListener(v -> {
//            String name = hotelNameEditText.getText().toString();
//            String price = priceEditText.getText().toString();
//
//            if (name.isEmpty() || price.isEmpty()) {
//                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            boolean inserted = dbHelper.insertBooking(name, price, selectedPayment);
//            if (inserted) {
//                Toast.makeText(this, "Booking saved", Toast.LENGTH_SHORT).show();
//
//                // Show booking summary below
//                bookingDisplayText.setVisibility(View.VISIBLE);
//                bookingDisplayText.setText("Booking Confirmed:\nHotel: " + name +
//                        "\nPrice: ৳" + price + "\nPayment: " + selectedPayment);
//            } else {
//                Toast.makeText(this, "Error saving booking", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        // Update Booking
//        updateBtn.setOnClickListener(v -> {
//            String name = hotelNameEditText.getText().toString();
//            String price = priceEditText.getText().toString();
//
//            boolean updated = dbHelper.updateBooking(name, price, selectedPayment);
//            if (updated) {
//                Toast.makeText(this, "Booking updated", Toast.LENGTH_SHORT).show();
//                bookingDisplayText.setText("Booking Updated:\nHotel: " + name +
//                        "\nPrice: ৳" + price + "\nPayment: " + selectedPayment);
//            } else {
//                Toast.makeText(this, "Error updating booking", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        // Delete Booking
//        deleteBtn.setOnClickListener(v -> {
//            String name = hotelNameEditText.getText().toString();
//
//            boolean deleted = dbHelper.deleteBooking(name);
//            if (deleted) {
//                Toast.makeText(this, "Booking deleted", Toast.LENGTH_SHORT).show();
//                hotelNameEditText.setText("");
//                priceEditText.setText("");
//                bookingDisplayText.setVisibility(View.GONE);
//            } else {
//                Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//}
