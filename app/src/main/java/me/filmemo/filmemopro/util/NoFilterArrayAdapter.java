package me.filmemo.filmemopro.util;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.List;

public class NoFilterArrayAdapter<T> extends ArrayAdapter<T> {

    private final Filter filter;

    public NoFilterArrayAdapter(@NonNull Context context, int resource, @NonNull List<T> objects) {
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

    @NonNull
    public static ArrayAdapter<CharSequence> createFromResource(@NonNull Context context, int textArrayResId, int textViewResId) {
        return new NoFilterArrayAdapter<>(
                context,
                textViewResId,
                Arrays.asList(context.getResources().getStringArray(textArrayResId)));
    }
}
