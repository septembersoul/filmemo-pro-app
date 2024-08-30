package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 29.11.2023.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentNameDescViewDialogBinding;
import me.filmemo.filmemopro.model.FilterViewModel;

/**
 * Bottom sheet which shows details for the selected filter.<br/>
 * Accepts filter ID as bundle argument.
 */
public class FilterViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_ID = "id";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        FragmentNameDescViewDialogBinding binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_name_desc_view_dialog, container, false
        );
        FilterViewModel model = new ViewModelProvider(this).get(FilterViewModel.class);
        String filterId = getArguments() != null ? getArguments().getString(ARG_ID) : "";
        model.init(filterId);
        model.getFilter().observe(this, filter -> binding.setModel(model));
        return binding.getRoot();
    }

}
