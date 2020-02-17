package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2018-07-31.
 */

import android.view.View;

import androidx.annotation.NonNull;

import java.util.List;

import me.filmemo.filmemopro.db.Lens;

/**
 * @author The New Medical Product Server LLC
 */
public class LensListRecyclerAdapter extends AbstractNameRecyclerAdapter<Lens> {

    private static final String TAG = "LensRecyclerAdapter";

    public LensListRecyclerAdapter(List<Lens> list, View.OnClickListener clickListener) {
        super(list, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull NameViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            Lens lens = getList().get(position);
            holder.getNameTextView().setText(lens.getTitle());
        }
    }

}
