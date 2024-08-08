package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 09.10.2023.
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
import me.filmemo.filmemopro.databinding.FragmentLensViewBinding;
import me.filmemo.filmemopro.model.LensViewModel;
import me.filmemo.filmemopro.util.StringUtil;

public class LensViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_LENS_ID = "id";

    private LensViewModel viewModel;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        FragmentLensViewBinding binding = DataBindingUtil.inflate(inflater, R.layout.fragment_lens_view, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        viewModel = new ViewModelProvider(this).get(LensViewModel.class);
        String lensId = getArguments() != null ? getArguments().getString(ARG_LENS_ID) : "";
        viewModel.init(lensId);
        viewModel.getLiveLens().observe(this, lens -> {
            if(lens != null) {
                viewModel.setFocalVisible(1, !StringUtil.isBlank(lens.getFocus1()));
                viewModel.setFocalVisible(2, !StringUtil.isBlank(lens.getFocus2()));
            }
        });
        binding.setModel(viewModel);

        return binding.getRoot();
    }

}
