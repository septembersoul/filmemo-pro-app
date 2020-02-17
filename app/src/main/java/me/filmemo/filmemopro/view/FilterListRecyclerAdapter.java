package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2018-08-08.
 */

import android.view.View;

import androidx.annotation.NonNull;

import java.util.List;

import me.filmemo.filmemopro.db.Filter;

/**
 * @author The New Medical Product Server LLC
 */
public class FilterListRecyclerAdapter extends AbstractNameRecyclerAdapter<Filter> {

    private static final String TAG = "FilterRecyclerAdapter";

    public FilterListRecyclerAdapter(List<Filter> list, View.OnClickListener clickListener) {
        super(list, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull NameViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            Filter filter = getList().get(position);
            holder.getNameTextView().setText(filter.getTitle());
        }
    }

}
