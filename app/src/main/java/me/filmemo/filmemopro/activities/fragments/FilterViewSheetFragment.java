package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 29.11.2023.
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
import me.filmemo.filmemopro.model.FilterViewModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Bottom sheet which shows details for the selected filter.<br/>
 * Accepts filter ID as bundle argument.
 */
public class FilterViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_ID = "id";

    private FilterViewModel model;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_name_desc_view_dialog, container, false);
        TextView title = view.findViewById(R.id.textTitle);
        TextView description = view.findViewById(R.id.textDescription);
        model = new ViewModelProvider(this).get(FilterViewModel.class);
        String filterId = getArguments() != null ? getArguments().getString(ARG_ID) : "";
        model.init(filterId);
        model.getFilter().observe(this, filter -> {
            if(filter != null) {
                title.setText(filter.getTitle());
                if (!StringUtil.isBlank(filter.getDescription()))
                    description.setText(filter.getDescription());
            }
        });
        return view;
    }

}
