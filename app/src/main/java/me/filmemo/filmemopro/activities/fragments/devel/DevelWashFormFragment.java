package me.filmemo.filmemopro.activities.fragments.devel;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.DevelTimePickerDialogFragment;
import me.filmemo.filmemopro.databinding.FragmentDevelWashFormBinding;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;

/*
 * Created by taraskortunov on 02.08.2024.
 */

/**
 * Form fragment with final wash process info.
 */
public class DevelWashFormFragment extends Fragment
        implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener {

    private DevelopmentEditViewModel viewModel;
    private FragmentDevelWashFormBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireParentFragment()).get(DevelopmentEditViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_devel_wash_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));

        binding.finalWashButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.finalWash.getEditText().getText().toString(), R.id.stopTimeButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.fixRemovalButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.fixRemoval.getEditText().getText().toString(), R.id.fixerTimeAButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.rinseAidButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.rinseAid.getEditText().getText().toString(), R.id.fixerTimeBButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });

        return binding.getRoot();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTimeSelected(String time, int buttonId) {
        if (buttonId == R.id.finalWashButton) {
            binding.finalWash.getEditText().setText(time);
        } else if (buttonId == R.id.fixRemovalButton) {
            binding.fixRemoval.getEditText().setText(time);
        } else if (buttonId == R.id.rinseAidButton) {
            binding.rinseAid.getEditText().setText(time);
        }
    }

}
