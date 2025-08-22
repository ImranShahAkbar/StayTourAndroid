package com.example.staytour;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.staytour.model.Hotel;
import java.util.*;

public class HotelListActivity extends AppCompatActivity {

    ListView hotelListView;
    SearchView searchView;
    List<Hotel> hotelList;
    HotelListAdapter adapter;
    DBHelper dbHelper;
    Set<String> unavailableHotels;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_list);

        hotelListView = findViewById(R.id.hotelListView);
        searchView = findViewById(R.id.searchView);
        hotelList = new ArrayList<>();
        unavailableHotels = new HashSet<>();
        dbHelper = new DBHelper(this);

        // Initialize static hotels in DB (if not already exists)
        initializeHotelsInDB();

        // Load hotel list
        loadUnavailableHotelNames();
        populateHotelList();

        adapter = new HotelListAdapter(this, hotelList);
        hotelListView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });
    }

    // ✅ Refresh list when coming back
    @Override
    protected void onResume() {
        super.onResume();
        hotelList.clear();
        unavailableHotels.clear();
        loadUnavailableHotelNames();
        populateHotelList();
        adapter.notifyDataSetChanged();
    }

    // ✅ List of default hotels (same order and ID as before)
    private void initializeHotelsInDB() {
        String[] names = {
                "Hotel Paradise", "Ocean View Inn", "Mountain Retreat",
                "City Central Hotel", "Sunset Resort", "Royal Heritage Inn",
                "Green Valley Stay", "Desert Mirage", "Forest Breeze Lodge",
                "The Grand Sapphire", "Lakeside View Hotel", "Aurora Luxury Suites"
        };

        String[] ratings = {"4.5", "4.2", "4.8", "4.1", "4.6", "4.3", "4.0", "4.4", "4.7", "4.9", "4.2", "5.0"};
        String[] prices = {"3000", "4000", "3500", "2800", "4500", "3900", "2600", "3200", "4100", "5200", "3100", "6000"};
        int[] images = {
                R.drawable.hotel_paradise, R.drawable.ocean_view_inn, R.drawable.mountain_retreat,
                R.drawable.city_central_hotel, R.drawable.sunset_resort, R.drawable.royal_heritage_inn,
                R.drawable.green_valley_stay, R.drawable.desert_mirage, R.drawable.baseline_hotel_24,
                R.drawable.baseline_hotel_24, R.drawable.baseline_hotel_24, R.drawable.baseline_hotel_24
        };

        for (int i = 0; i < names.length; i++) {
            dbHelper.insertHotelIfNotExists(names[i], ratings[i], prices[i], images[i]);
        }
    }

    // ✅ Load unavailable hotels (availability = 0)
    private void loadUnavailableHotelNames() {
        Cursor cursor = dbHelper.getAllHotels();
        int nameIndex = cursor.getColumnIndex("name");
        int availIndex = cursor.getColumnIndex("availability");

        while (cursor.moveToNext()) {
            if (nameIndex == -1 || availIndex == -1) continue;

            String name = cursor.getString(nameIndex);
            int availability = cursor.getInt(availIndex);
            if (availability == 0) {
                unavailableHotels.add(name.trim().toLowerCase());
            }
        }
        cursor.close();
    }

    // ✅ Populate list of available hotels only
    private void populateHotelList() {
        addIfAvailable("Hotel Paradise", R.drawable.hotel_paradise, "4.5", "3000");
        addIfAvailable("Ocean View Inn", R.drawable.ocean_view_inn, "4.2", "4000");
        addIfAvailable("Mountain Retreat", R.drawable.mountain_retreat, "4.8", "3500");
        addIfAvailable("City Central Hotel", R.drawable.city_central_hotel, "4.1", "2800");
        addIfAvailable("Sunset Resort", R.drawable.sunset_resort, "4.6", "4500");
        addIfAvailable("Royal Heritage Inn", R.drawable.royal_heritage_inn, "4.3", "3900");
        addIfAvailable("Green Valley Stay", R.drawable.green_valley_stay, "4.0", "2600");
        addIfAvailable("Desert Mirage", R.drawable.desert_mirage, "4.4", "3200");
        addIfAvailable("Forest Breeze Lodge", R.drawable.baseline_hotel_24, "4.7", "4100");
        addIfAvailable("The Grand Sapphire", R.drawable.baseline_hotel_24, "4.9", "5200");
        addIfAvailable("Lakeside View Hotel", R.drawable.baseline_hotel_24, "4.2", "3100");
        addIfAvailable("Aurora Luxury Suites", R.drawable.baseline_hotel_24, "5.0", "6000");
    }

    // ✅ Add to list only if not booked
    private void addIfAvailable(String name, int imageResId, String rating, String price) {
        if (!unavailableHotels.contains(name.trim().toLowerCase())) {
            hotelList.add(new Hotel(name, imageResId, rating, price));
        }
    }
}
