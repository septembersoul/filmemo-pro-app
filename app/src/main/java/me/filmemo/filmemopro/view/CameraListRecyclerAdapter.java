package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2018-05-22.
 */

import android.view.View;

import androidx.annotation.NonNull;

import java.util.List;

import me.filmemo.filmemopro.db.Camera;

/**
 * @author The New Medical Product Server LLC
 */
public class CameraListRecyclerAdapter extends AbstractNameRecyclerAdapter<Camera> {

    private static final String TAG = "CameraRecyclerAdapter";

    public CameraListRecyclerAdapter(List<Camera> list, View.OnClickListener clickListener) {
        super(list, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull NameViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            Camera camera = getList().get(position);
            holder.getNameTextView().setText(camera.getTitle());
        }
    }

}
