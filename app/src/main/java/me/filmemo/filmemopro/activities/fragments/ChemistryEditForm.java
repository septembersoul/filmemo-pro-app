package me.filmemo.filmemopro.activities.fragments;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentChemistryEditFormBinding;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.model.ChemistryEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Edit form for chemistry items.<br/>
 * Activities that contain this fragment must implement the
 * {@link ChemistryEditForm.OnFormSubmitListener} interface
 * to handle interaction events.
 */
@Deprecated
public class ChemistryEditForm extends Fragment {


    private OnFormSubmitListener mListener;
    private ChemistryEditViewModel viewModel;
    private String chemistryId;
    private EditText brandText;

    public ChemistryEditForm() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extractExtra();
        viewModel = new ViewModelProvider(this).get(ChemistryEditViewModel.class);
        //viewModel.setTypeKeys(DataUtil.chemistryTypes());
        viewModel.init(chemistryId);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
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

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFormSubmitListener) {
            mListener = (OnFormSubmitListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFormSubmitListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    private synchronized void onSave() {
        if(validate()) {
            viewModel.save(new DefaultDataSaveTaskListener(getContext()));
            if (mListener != null) {
                mListener.onFormSubmit(viewModel.getChemistry().getValue());
            }
        }
    }

    private void extractExtra() {
        Bundle extras = getActivity().getIntent().getExtras();
        if (extras != null) {
            chemistryId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
        }
    }

    private boolean validate() {
        if (StringUtil.isBlank(brandText.getText())) {
            brandText.setError(getString(R.string.error_empty_field));
            return false;
        }
        return true;
    }

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     * <p>
     * See the Android Training lesson <a href=
     * "http://developer.android.com/training/basics/fragments/communicating.html"
     * >Communicating with Other Fragments</a> for more information.
     */
    public interface OnFormSubmitListener {
        void onFormSubmit(Chemistry chemistry);
    }
}
