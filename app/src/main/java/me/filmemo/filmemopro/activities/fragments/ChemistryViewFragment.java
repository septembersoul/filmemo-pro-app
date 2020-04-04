package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 17.03.2020.
 */

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentChemistryViewBinding;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.model.ChemistryViewModel;

public class ChemistryViewFragment extends DialogFragment {

    private static final String EXTRA_DATA = "data";

    private ChemistryViewModel viewModel;

    public ChemistryViewFragment() {
    }

    public static ChemistryViewFragment newInstance(Chemistry chemistry) {
        ChemistryViewFragment fragment = new ChemistryViewFragment();
        Bundle args = new Bundle();
        args.putSerializable(EXTRA_DATA, chemistry);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        FragmentChemistryViewBinding binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_chemistry_view, null, false
        );
        binding.setLifecycleOwner(getActivity());
        binding.setModel(viewModel);
        View view = binding.getRoot();

        builder.setView(view)
                .setPositiveButton(R.string.close, (dialog, id) -> dismiss());

        return builder.create();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Chemistry serializable = (Chemistry) getArguments().getSerializable(EXTRA_DATA);
        viewModel = new ViewModelProvider(this).get(ChemistryViewModel.class);
        viewModel.setChemistry((Chemistry) getArguments().getSerializable(EXTRA_DATA));
    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
//    {
//        FragmentChemistryViewBinding binding = DataBindingUtil.inflate(
//                inflater, R.layout.fragment_chemistry_view, container, false
//        );
//        binding.setLifecycleOwner(getActivity());
//        binding.setModel(viewModel);
//
//        return binding.getRoot();
////        return inflater.inflate(R.layout.fragment_chemistry_view, container);
//    }

//    @Override
//    public void onResume() {
//        super.onResume();
//        if(getDialog()!=null) {
//            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
//            params.height = getResources().getDimensionPixelSize(R.dimen.dialog_manual_height);
////        params.height = LayoutParams.MATCH_PARENT;
//            getDialog().getWindow().setAttributes(params);
//        }
//    }
}
