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
import me.filmemo.filmemopro.databinding.FragmentDevelAgitationFormBinding;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;

/*
 * Created by taraskortunov on 02.08.2024.
 */
public class DevelAgitationFormFragment extends Fragment
        implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener {

    private DevelopmentEditViewModel viewModel;
    private FragmentDevelAgitationFormBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireParentFragment()).get(DevelopmentEditViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_devel_agitation_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));

        binding.startTimeButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.startTime.getEditText().getText().toString(), R.id.startTimeButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.furtherTimeButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.furtherTime.getEditText().getText().toString(), R.id.furtherTimeButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.repeatTimeButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.repeatTime.getEditText().getText().toString(), R.id.repeatTimeButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });

        return binding.getRoot();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTimeSelected(String time, int buttonId) {
        if (buttonId == R.id.startTimeButton) {
            binding.startTime.getEditText().setText(time);
        } else if (buttonId == R.id.furtherTimeButton) {
            binding.furtherTime.getEditText().setText(time);
        } else if (buttonId == R.id.repeatTimeButton) {
            binding.repeatTime.getEditText().setText(time);
        }
    }
}
