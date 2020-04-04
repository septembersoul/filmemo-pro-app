package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 24.03.2020.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.db.DevelopmentInfo;

/**
 * Edit form for film development information.<br/>
 * Activities that contain this fragment must implement the
 * {@link DevelopmentEditFragment.OnFormSubmitListener} interface
 * to handle interaction events.
 */
public class DevelopmentEditFragment extends Fragment {

    private OnFormSubmitListener mListener;
    private String entryId;

    public DevelopmentEditFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extractExtra();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_development_edit, container, false);
        return view;
    }

    private void extractExtra() {
        Bundle extras = getActivity().getIntent().getExtras();
        if (extras != null) {
            entryId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
        }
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
        void onFormSubmit(DevelopmentInfo object);
    }

}
