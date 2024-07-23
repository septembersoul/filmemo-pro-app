package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 08.10.2023.
 */

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputLayout;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.model.CameraModel;

public class CameraEditSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_CAMERA_ID = "id";

    private CameraModel model;

    private TextInputLayout titleField;
    private TextInputLayout descriptionField;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_name_desc_form_dialog, container, false);
        final Button saveButton = view.findViewById(R.id.saveButton);
        titleField = view.findViewById(R.id.ffTitle);
        descriptionField = view.findViewById(R.id.ffDescription);
        model = new ViewModelProvider(this).get(CameraModel.class);
        String cameraId = getArguments() != null ? getArguments().getString(ARG_CAMERA_ID) : "";
        model.init(cameraId);
        //todo Changes won't survive screen rotation
        model.getCamera().observe(this, camera -> {
            if(camera != null) {
                titleField.getEditText().setText(camera.getTitle());
                descriptionField.getEditText().setText(camera.getDescription());
            }
        });
        saveButton.setOnClickListener(viewObj -> {
            if(TextUtils.isEmpty(titleField.getEditText().getText())) {
                titleField.setError(getString(R.string.error_empty_field));
            } else {
                save();
            }
        });
        return view;
    }

    private void save() {
        Camera c = model.getCamera().getValue();
        if(c != null) {
            c.setTitle(titleField.getEditText().getText().toString());
            c.setDescription(descriptionField.getEditText().getText().toString());
            model.saveCamera(new DefaultDataSaveTaskListener(getContext()));
        }
        dismiss();
    }

}
