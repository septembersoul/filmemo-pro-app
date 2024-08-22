package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 08.10.2023.
 */

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputLayout;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentNameDescFormDialogBinding;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.model.FilterViewModel;

public class FilterEditSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_FILTER_ID = "id";

    private FilterViewModel model;

    private TextInputLayout titleField;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_name_desc_form_dialog, container, false);
        FragmentNameDescFormDialogBinding binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_name_desc_form_dialog, container, false);
        titleField = binding.ffTitle;
        model = new ViewModelProvider(this).get(FilterViewModel.class);
        String cameraId = getArguments() != null ? getArguments().getString(ARG_FILTER_ID) : "";
        model.init(cameraId);
        model.getFilter().observe(this, camera -> binding.setModel(model));
        binding.saveButton.setOnClickListener(viewObj -> {
            EditText editText = titleField.getEditText();
            if(editText != null && TextUtils.isEmpty(editText.getText())) {
                titleField.setError(getString(R.string.error_empty_field));
            } else {
                save();
            }
        });
        return binding.getRoot();
    }

    private void save() {
        Filter c = model.getFilter().getValue();
        if(c != null) {
            model.saveFilter(new DefaultDataSaveTaskListener(getContext()));
        }
        dismiss();
    }

}
