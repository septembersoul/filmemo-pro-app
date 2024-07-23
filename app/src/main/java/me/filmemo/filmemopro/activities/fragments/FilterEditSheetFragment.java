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
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputLayout;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.model.FilterViewModel;

public class FilterEditSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_FILTER_ID = "id";

    private FilterViewModel model;

    private TextInputLayout titleField;
    private TextInputLayout descriptionField;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_name_desc_form_dialog, container, false);
        final Button saveButton = view.findViewById(R.id.saveButton);
        titleField = view.findViewById(R.id.ffTitle);
        descriptionField = view.findViewById(R.id.ffDescription);
        model = new ViewModelProvider(this).get(FilterViewModel.class);
        String cameraId = getArguments() != null ? getArguments().getString(ARG_FILTER_ID) : "";
        model.init(cameraId);
        //todo Changes won't survive screen rotation
        model.getFilter().observe(this, camera -> {
            if(camera != null) {
                titleField.getEditText().setText(camera.getTitle());
                descriptionField.getEditText().setText(camera.getDescription());
            }
        });
        saveButton.setOnClickListener(viewObj -> {
            EditText editText = titleField.getEditText();
            if(editText != null && TextUtils.isEmpty(editText.getText())) {
                titleField.setError(getString(R.string.error_empty_field));
            } else {
                save();
            }
        });
        return view;
    }

    private void save() {
        Filter c = model.getFilter().getValue();
        if(c != null) {
            c.setTitle(titleField.getEditText().getText().toString());
            c.setDescription(descriptionField.getEditText().getText().toString());
            model.saveFilter(new DefaultDataSaveTaskListener(getContext()));
        }
        dismiss();
    }

}
