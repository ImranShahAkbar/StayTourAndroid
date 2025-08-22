package com.example.staytour;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import com.example.staytour.model.Hotel;
import java.util.*;

public class HotelListAdapter extends ArrayAdapter<Hotel> implements Filterable {

    private Context context;
    private List<Hotel> hotelList;
    private List<Hotel> filteredList;

    public HotelListAdapter(Context context, List<Hotel> hotels) {
        super(context, 0, hotels);
        this.context = context;
        this.hotelList = hotels;
        this.filteredList = new ArrayList<>(hotels);
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public Hotel getItem(int position) {
        return filteredList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Hotel hotel = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_hotel, parent, false);
        }

        TextView name = convertView.findViewById(R.id.hotelName);
        TextView rating = convertView.findViewById(R.id.hotelRating);
        TextView price = convertView.findViewById(R.id.hotelPrice);
        ImageView image = convertView.findViewById(R.id.hotelImage);
        Button bookBtn = convertView.findViewById(R.id.bookButton);

        name.setText(hotel.getName());
        rating.setText("Rating: " + hotel.getRating());
        price.setText("৳" + hotel.getPrice() + "/night");
        image.setImageResource(hotel.getImageResId());

        bookBtn.setOnClickListener(v -> {
            Intent intent = new Intent(context, HotelDetailsActivity.class);
            intent.putExtra("name", hotel.getName());
            intent.putExtra("rating", hotel.getRating());
            intent.putExtra("price", hotel.getPrice());
            intent.putExtra("image", hotel.getImageResId());
            context.startActivity(intent);
        });

        return convertView;
    }

    // 🔍 Filter implementation
    @Override
    public Filter getFilter() {
        return hotelFilter;
    }

    private final Filter hotelFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Hotel> results = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                results.addAll(hotelList);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Hotel h : hotelList) {
                    if (h.getName().toLowerCase().contains(filterPattern)) {
                        results.add(h);
                    }
                }
            }

            FilterResults filterResults = new FilterResults();
            filterResults.values = results;
            return filterResults;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredList.clear();
            filteredList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };
}
