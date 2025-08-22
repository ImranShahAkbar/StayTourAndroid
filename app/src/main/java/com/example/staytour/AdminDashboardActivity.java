package com.example.staytour;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AdminDashboardActivity extends AppCompatActivity {

    ListView bookingList;
    DBHelper dbHelper;
    BookingAdapter adapter;
    ArrayList<Booking> bookings;

    TextView txtAccepted, txtCanceled, txtProfit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        bookingList = findViewById(R.id.adminBookingList);
        txtAccepted = findViewById(R.id.txtAccepted);
        txtCanceled = findViewById(R.id.txtCanceled);
        txtProfit = findViewById(R.id.txtProfit);

        dbHelper = new DBHelper(this);
        bookings = new ArrayList<>();

        // 🔔 Show notification if there are new unnotified bookings
        int newBookingCount = dbHelper.getUnnotifiedBookingCount();
        if (newBookingCount > 0) {
            Toast.makeText(this, "🔔 New Bookings: " + newBookingCount, Toast.LENGTH_LONG).show();
        }

        // ✅ Mark all as notified
        dbHelper.markAllBookingsAsNotified();

        loadBookings();
    }

    private void loadBookings() {
        bookings.clear();
        int acceptedCount = 0;
        int canceledCount = 0;
        int totalProfit = 0;

        Cursor cursor = dbHelper.getAllBookings();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String hotel = cursor.getString(1);
            String customer = cursor.getString(2);
            String room = cursor.getString(3);
            String guest = cursor.getString(4);
            String date = cursor.getString(5);
            String time = cursor.getString(6);
            String phone = cursor.getString(8);
            String amount = cursor.getString(9);
            int status = cursor.getInt(12);

            // Profit and count stats
            if (status == 1) {
                acceptedCount++;
                try {
                    totalProfit += Integer.parseInt(amount);
                } catch (NumberFormatException ignored) {}
            } else if (status == 2) {
                canceledCount++;
            }

            // Choose correct hotel image
            int imageResId = R.drawable.baseline_hotel_24;
            switch (hotel.trim().toLowerCase()) {
                case "hotel paradise": imageResId = R.drawable.hotel_paradise; break;
                case "ocean view inn": imageResId = R.drawable.ocean_view_inn; break;
                case "mountain retreat": imageResId = R.drawable.mountain_retreat; break;
                case "city central hotel": imageResId = R.drawable.city_central_hotel; break;
                case "sunset resort": imageResId = R.drawable.sunset_resort; break;
                case "royal heritage inn": imageResId = R.drawable.royal_heritage_inn; break;
                case "green valley stay": imageResId = R.drawable.green_valley_stay; break;
                case "desert mirage": imageResId = R.drawable.desert_mirage; break;
                case "forest breeze lodge":
                case "the grand sapphire":
                case "lakeside view hotel":
                case "aurora luxury suites":
                    imageResId = R.drawable.baseline_hotel_24; break;
            }

            // Show pending and accepted, skip canceled
            if (status != 2) {
                bookings.add(new Booking(id, customer, hotel, room, guest, date, time, phone, amount, status, imageResId));
            }
        }

        adapter = new BookingAdapter();
        bookingList.setAdapter(adapter);

        txtAccepted.setText("✅ Accepted: " + acceptedCount);
        txtCanceled.setText("❌ Canceled: " + canceledCount);
        txtProfit.setText("💰 Total Profit: ৳" + totalProfit);
    }

    // ✅ Adapter
    class BookingAdapter extends BaseAdapter {
        @Override
        public int getCount() { return bookings.size(); }
        @Override
        public Object getItem(int i) { return bookings.get(i); }
        @Override
        public long getItemId(int i) { return bookings.get(i).id; }

        @Override
        public View getView(int i, View view, android.view.ViewGroup parent) {
            if (view == null) {
                view = LayoutInflater.from(AdminDashboardActivity.this)
                        .inflate(R.layout.booking_item, parent, false);
            }

            Booking b = bookings.get(i);
            TextView info = view.findViewById(R.id.bookingInfo);
            ImageView hotelImg = view.findViewById(R.id.bookingHotelImage);
            Button accept = view.findViewById(R.id.btnAccept);
            Button cancel = view.findViewById(R.id.btnCancel);

            hotelImg.setImageResource(b.imageResId);

            String statusText = b.status == 1 ? "✅ Confirmed"
                    : b.status == 2 ? "❌ Canceled"
                    : "⏳ Pending";

            info.setText("Customer: " + b.customer +
                    "\nPhone: " + b.phone +
                    "\nHotel: " + b.hotel +
                    "\nRoom: " + b.room + " | Guests: " + b.guest +
                    "\nDate: " + b.date + " " + b.time +
                    "\nAmount: ৳" + b.amount +
                    "\nStatus: " + statusText);

            boolean isFinal = (b.status == 1 || b.status == 2);
            if (isFinal) {
                accept.setVisibility(View.GONE);
                cancel.setVisibility(View.GONE);
            } else {
                accept.setVisibility(View.VISIBLE);
                cancel.setVisibility(View.VISIBLE);
            }

            accept.setOnClickListener(v -> {
                boolean success = dbHelper.confirmBookingById(b.id); // updates booking + marks hotel unavailable
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Booking Accepted", Toast.LENGTH_SHORT).show();
                    loadBookings();
                }
            });

            cancel.setOnClickListener(v -> {
                new AlertDialog.Builder(AdminDashboardActivity.this)
                        .setTitle("Cancel Booking")
                        .setMessage("Are you sure you want to cancel?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            boolean success = dbHelper.cancelBookingById(b.id);
                            if (success) {
                                Toast.makeText(AdminDashboardActivity.this, "Booking Canceled", Toast.LENGTH_SHORT).show();
                                loadBookings();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            });

            return view;
        }
    }

    // ✅ Booking class
    class Booking {
        int id, status;
        String customer, hotel, room, guest, date, time, phone, amount;
        int imageResId;

        Booking(int id, String customer, String hotel, String room, String guest,
                String date, String time, String phone, String amount, int status, int imageResId) {
            this.id = id;
            this.customer = customer;
            this.hotel = hotel;
            this.room = room;
            this.guest = guest;
            this.date = date;
            this.time = time;
            this.phone = phone;
            this.amount = amount;
            this.status = status;
            this.imageResId = imageResId;
        }
    }
}
