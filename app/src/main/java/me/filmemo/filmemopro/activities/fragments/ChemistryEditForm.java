package me.filmemo.filmemopro.activities.fragments;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.model.ChemistryEditViewModel;

/**
 * Edit form for chemistry items.<br/>
 * Activities that contain this fragment must implement the
 * {@link ChemistryEditForm.OnFormSubmitListener} interface
 * to handle interaction events.
 */
public class ChemistryEditForm extends Fragment {


    private OnFormSubmitListener mListener;

    private ChemistryEditViewModel viewModel;

    public ChemistryEditForm() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        List<String> chemistryTypes = new ArrayList<>();
        viewModel = new ViewModelProvider(this).get(ChemistryEditViewModel.class);
//        viewModel.init();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_chemistry_edit_form, container, false);
    }

    // TODO: Rename method, update argument and hook method into UI event
    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
//            mListener.onFragmentInteraction(uri);
        }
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
