package me.filmemo.filmemopro.util;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import java.util.List;

public class NoFilterArrayAdapter extends ArrayAdapter<String> {

    private final Filter filter;

    public NoFilterArrayAdapter(@NonNull Context context, int resource, @NonNull List<String> objects) {
        super(context, resource, objects);
        filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                var results = new FilterResults();
                results.values = objects;
                results.count = objects.size();
                return results;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                notifyDataSetChanged();
            }
        };
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return filter;
    }
}
