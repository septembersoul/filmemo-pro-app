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
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputLayout;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentChemistryEditFormBinding;
import me.filmemo.filmemopro.model.ChemistryEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;
import me.filmemo.filmemopro.util.StringUtil;

public class ChemistryEditSheetFragment extends BottomSheetDialogFragment {

    /**
     * Entry ID
     */
    public static final String ARG_ID = "id";
    private ChemistryEditViewModel viewModel;
    private TextInputLayout brandText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        var chemistryId = getArguments() != null ? getArguments().getString(ARG_ID) : "";
        viewModel = new ViewModelProvider(this).get(ChemistryEditViewModel.class);
        //viewModel.setTypeKeys(DataUtil.chemistryTypes());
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
        brandText = binding.brand;
        view.findViewById(R.id.saveButton).setOnClickListener(viewObj -> onSave());

        ArrayAdapter<String> typeSpinAdapter = new NoFilterArrayAdapter<>(
                requireContext(),
                R.layout.spinner_text_view,
                DataUtil.chemistryTypeStrings(resources)
        );
        var typeList = (AutoCompleteTextView)binding.typeSelect.getEditText();
        if (typeList != null) {
            typeList.setAdapter(typeSpinAdapter);
            // This is required to disable filter in AutoCompleteTextView
//            viewModel.getChemistry().observe(requireActivity(),
//                    chemistry -> typeList.setText(
//                            DataUtil.chemistryTypeToTranslatedString(chemistry.getType(), getResources()),
//                            false));
        }

        return view;
    }

    private synchronized void onSave() {
        if(validate()) {
            viewModel.save(new DefaultDataSaveTaskListener(getContext()));
            dismiss();
        }
    }

    private boolean validate() {
        if (StringUtil.isBlank(brandText.getEditText().getText())) {
            brandText.setError(getString(R.string.error_empty_field));
            return false;
        }
        return true;
    }
}
