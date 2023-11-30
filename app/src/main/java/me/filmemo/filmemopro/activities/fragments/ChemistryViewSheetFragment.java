package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 30.11.2023.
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
import me.filmemo.filmemopro.databinding.FragmentChemistryViewBinding;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.model.ChemistryViewModel;

public class ChemistryViewSheetFragment extends BottomSheetDialogFragment {

    /**
     * Entry ID
     */
    public static final String ARG_OBJECT = "object";
    private ChemistryViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        var serializable = getArguments() != null
                ? (Chemistry) getArguments().getSerializable(ARG_OBJECT)
                : null;
        viewModel = new ViewModelProvider(this).get(ChemistryViewModel.class);
        viewModel.setChemistry(serializable);

        FragmentChemistryViewBinding binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_chemistry_view, null, false
        );
        binding.setLifecycleOwner(getActivity());
        binding.setModel(viewModel);

        return binding.getRoot();
    }

}
