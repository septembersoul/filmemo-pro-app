package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 11.12.2023.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentFrameViewBinding;
import me.filmemo.filmemopro.model.FrameViewModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Shows single frame information.
 */
public class FrameViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_ID = "id";

    private FrameViewModel viewModel;
//    private String frameId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(FrameViewModel.class);
        if (getArguments() != null) {
            var frameId = getArguments().getString(ARG_ID);
            if (!StringUtil.isBlank(frameId)) {
                viewModel.init(frameId);
                viewModel.getLiveFrame().observe(this, frame -> viewModel.onFrameLoaded());
            }
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        FragmentFrameViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.fragment_frame_view, container, true);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setModel(viewModel);
        return binding.getRoot();
    }

}
