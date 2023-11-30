package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.model.CameraModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Bottom sheet which shows details for the selected camera.<br/>
 * Accepts camera ID as bundle argument.
 */
public class CameraViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_ID = "id";

    private CameraModel model;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_name_desc_view_dialog, container, false);
        TextView title = view.findViewById(R.id.textTitle);
        TextView description = view.findViewById(R.id.textDescription);
        model = new ViewModelProvider(this).get(CameraModel.class);
        String cameraId = getArguments() != null ? getArguments().getString(ARG_ID) : "";
        model.init(cameraId);
        model.getCamera().observe(this, camera -> {
            if(camera != null) {
                title.setText(camera.getTitle());
                if (!StringUtil.isBlank(camera.getDescription()))
                    description.setText(camera.getDescription());
            }
        });
        return view;
    }

}
