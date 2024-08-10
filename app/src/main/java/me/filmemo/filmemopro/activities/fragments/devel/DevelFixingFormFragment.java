package me.filmemo.filmemopro.activities.fragments.devel;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.DevelTimePickerDialogFragment;
import me.filmemo.filmemopro.databinding.FragmentDevelFixingFormBinding;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;

/*
 * Created by taraskortunov on 01.08.2024.
 */

/**
 * Form fragment with stop bath / fixer information
 */
public class DevelFixingFormFragment extends Fragment
        implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener {

    private DevelopmentEditViewModel viewModel;
    private FragmentDevelFixingFormBinding binding;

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
                .inflate(inflater, R.layout.fragment_devel_fixing_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));

        binding.stopTimeButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.stopTime.getEditText().getText().toString(), R.id.stopTimeButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.fixerTimeAButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.fixerTimeA.getEditText().getText().toString(), R.id.fixerTimeAButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.fixerTimeBButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.fixerTimeB.getEditText().getText().toString(), R.id.fixerTimeBButton);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel.getStopBathList().observe(getViewLifecycleOwner(), list -> {
            ArrayAdapter<String> adapter = new NoFilterArrayAdapter<>(
                    requireContext(),
                    R.layout.spinner_text_view,
                    DataUtil.collectTitles(list)
            );
            var select = (AutoCompleteTextView) binding.stopBath.getEditText();
            if (select != null) {
                select.setAdapter(adapter);
            }
        });

        viewModel.getFixerList().observe(getViewLifecycleOwner(), list -> {
            ArrayAdapter<String> adapter = new NoFilterArrayAdapter<>(
                    requireContext(),
                    R.layout.spinner_text_view,
                    DataUtil.collectTitles(list)
            );
            var select = (AutoCompleteTextView) binding.fixer.getEditText();
            if (select != null) {
                select.setAdapter(adapter);
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTimeSelected(String time, int buttonId) {
        if (buttonId == R.id.stopTimeButton) {
            binding.stopTime.getEditText().setText(time);
        } else if (buttonId == R.id.fixerTimeAButton) {
            binding.fixerTimeA.getEditText().setText(time);
        } else if (buttonId == R.id.fixerTimeBButton) {
            binding.fixerTimeB.getEditText().setText(time);
        }
    }

}
