package me.filmemo.filmemopro.activities.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import me.filmemo.filmemopro.R;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link OnFormSubmitListener} interface
 * to handle interaction events.
 */
@Deprecated
public class NameDescFormFragment extends Fragment {

    private OnFormSubmitListener mListener;
    private EditText titleField;
    private EditText descriptionField;
    //private Button saveButton;

    public NameDescFormFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_name_desc_form, container, false);
        final Button saveButton = view.findViewById(R.id.saveButton);
        titleField = view.findViewById(R.id.ffTitle);
        descriptionField = view.findViewById(R.id.ffDescription);
        saveButton.setOnClickListener(viewObj -> {
            if(TextUtils.isEmpty(titleField.getText())) {
                titleField.setError(getString(R.string.error_empty_field));
            } else {
                if (mListener != null) {
                    mListener.onFormSubmit(titleField.getText().toString(), descriptionField.getText().toString());
                }
            }
        });
        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnFormSubmitListener) {
            mListener = (OnFormSubmitListener) context;
        } else {
            throw new RuntimeException(context
                    + " must implement OnFormSubmitListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public String getTitleValue() {
        if(titleField != null) {
            return titleField.getText().toString();
        }
        return "";
    }

    public String getDescriptionValue() {
        if(descriptionField != null) {
            return descriptionField.getText().toString();
        }
        return "";
    }

    public void setTitleValue(String val) {
        if(titleField != null) {
            titleField.setText(val);
        }
    }

    public void setDescriptionValue(String val) {
        if(descriptionField != null) {
            descriptionField.setText(val);
        }
    }

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     */
    public interface OnFormSubmitListener {
        void onFormSubmit(String title, String description);
    }
}
