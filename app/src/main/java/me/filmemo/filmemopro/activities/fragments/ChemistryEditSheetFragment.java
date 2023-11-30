package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentChemistryEditFormBinding;
import me.filmemo.filmemopro.model.ChemistryEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.StringUtil;

public class ChemistryEditSheetFragment extends BottomSheetDialogFragment {

    /**
     * Entry ID
     */
    public static final String ARG_ID = "id";
    private ChemistryEditViewModel viewModel;
    private EditText brandText;

    private ResultListener<Boolean> resultListener;

    public void setResultListener(ResultListener<Boolean> resultListener) {
        this.resultListener = resultListener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        var chemistryId = getArguments() != null ? getArguments().getString(ARG_ID) : "";
        viewModel = new ViewModelProvider(this).get(ChemistryEditViewModel.class);
        viewModel.setTypeKeys(DataUtil.chemistryTypes());
        viewModel.init(chemistryId);
        Resources resources = getResources();
        FragmentChemistryEditFormBinding binding =
                DataBindingUtil.inflate(inflater, R.layout.fragment_chemistry_edit_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when object is loaded from DB.
        // Otherwise spinner selection is not properly populated.
        viewModel.getChemistry().observe(getViewLifecycleOwner(), chemistry -> binding.setModel(viewModel));
//        binding.setModel(viewModel);
        View view = binding.getRoot();
        brandText = view.findViewById(R.id.brand);
        Spinner typeSelect = view.findViewById(R.id.typeSelect);
        view.findViewById(R.id.saveButton).setOnClickListener(viewObj -> onSave());

        ArrayAdapter<String> typeSpinAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                DataUtil.chemistryTypeStrings(resources)
        );
        typeSpinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSelect.setAdapter(typeSpinAdapter);

        return view;
    }

    private synchronized void onSave() {
        if(validate()) {
            viewModel.save();
            if (resultListener != null)
                resultListener.onResult(true);
            dismiss();
        }
    }

    private boolean validate() {
        if (StringUtil.isBlank(brandText.getText())) {
            brandText.setError(getString(R.string.error_empty_field));
            return false;
        }
        return true;
    }
}
