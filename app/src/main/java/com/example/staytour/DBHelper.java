package com.example.staytour;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "StayTour.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Hotels table
        db.execSQL("CREATE TABLE IF NOT EXISTS hotels (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE, " +
                "rating TEXT, " +
                "price TEXT, " +
                "image INTEGER, " +
                "availability INTEGER)");

        // Bookings table
        db.execSQL("CREATE TABLE IF NOT EXISTS bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "hotel TEXT, " +
                "customer TEXT, " +
                "room TEXT, " +
                "guest TEXT, " +
                "date TEXT, " +
                "time TEXT, " +
                "email TEXT, " +
                "phone TEXT, " +
                "amount TEXT, " +
                "created_at TEXT, " +
                "notified INTEGER DEFAULT 0, " +
                "status INTEGER DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS hotels");
        db.execSQL("DROP TABLE IF EXISTS bookings");
        onCreate(db);
    }

    // ✅ Insert hotel only if it doesn't already exist
    public void insertHotelIfNotExists(String name, String rating, String price, int image) {
        SQLiteDatabase db = this.getWritableDatabase();
        String normalized = name.trim().toLowerCase();

        Cursor cursor = db.rawQuery("SELECT * FROM hotels WHERE name=?", new String[]{normalized});
        if (!cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put("name", normalized);
            values.put("rating", rating);
            values.put("price", price);
            values.put("image", image);
            values.put("availability", 1); // Available
            db.insert("hotels", null, values);
        }
        cursor.close();
    }

    // ✅ Check if hotel is available
    public int getAvailability(String hotelName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT availability FROM hotels WHERE name=?", new String[]{hotelName.trim().toLowerCase()});
        int result = 1;
        if (cursor.moveToFirst()) {
            result = cursor.getInt(0);
        }
        cursor.close();
        return result;
    }

    // ✅ Get all hotels
    public Cursor getAllHotels() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM hotels", null);
    }

    // ✅ Save new booking
    public boolean insertBooking(String hotel, String customer, String room, String guest,
                                 String date, String time, String email, String phone, String amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("hotel", hotel.trim().toLowerCase());
        values.put("customer", customer);
        values.put("room", room);
        values.put("guest", guest);
        values.put("date", date);
        values.put("time", time);
        values.put("email", email);
        values.put("phone", phone);
        values.put("amount", amount);
        values.put("created_at", String.valueOf(System.currentTimeMillis()));
        values.put("notified", 0);
        values.put("status", 0); // Pending
        long res = db.insert("bookings", null, values);
        return res != -1;
    }

    // ✅ Get all bookings
    public Cursor getAllBookings() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM bookings ORDER BY id DESC", null);
    }

    // ✅ Count new bookings (not yet notified)
    public int getUnnotifiedBookingCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM bookings WHERE notified=0", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ✅ Mark all bookings as notified
    public void markAllBookingsAsNotified() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("notified", 1);
        db.update("bookings", values, null, null);
    }

    // ✅ Accept booking and mark hotel unavailable
    public boolean confirmBookingById(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Get hotel name from booking
        Cursor cursor = db.rawQuery("SELECT hotel FROM bookings WHERE id=?", new String[]{String.valueOf(bookingId)});
        if (cursor.moveToFirst()) {
            String hotelName = cursor.getString(0).trim().toLowerCase();

            // Update booking status
            ContentValues updateBooking = new ContentValues();
            updateBooking.put("status", 1); // Accepted
            db.update("bookings", updateBooking, "id=?", new String[]{String.valueOf(bookingId)});

            // Mark hotel as unavailable
            ContentValues updateHotel = new ContentValues();
            updateHotel.put("availability", 0);
            db.update("hotels", updateHotel, "name=?", new String[]{hotelName});
        }
        cursor.close();
        return true;
    }

    // ❌ Cancel booking
    public boolean cancelBookingById(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", 2); // Canceled
        int result = db.update("bookings", values, "id=?", new String[]{String.valueOf(bookingId)});
        return result > 0;
    }
}
