package me.filmemo.filmemopro.activities.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import me.filmemo.filmemopro.R;

/**
 * Template fragment for viewing entities with name and description values.
 */
@Deprecated
public class NameDescViewFragment extends Fragment {

    public NameDescViewFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_name_desc_view, container, false);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override
    public void onDetach() {
        super.onDetach();
    }

    public void setTitleValue(String val) {
        View view = getView();
        if(view != null) {
            TextView name = view.findViewById(R.id.nameText);
            name.setText(val);
        }
    }

    public void setDescriptionValue(String val) {
        View view = getView();
        if(view != null) {
            TextView name = view.findViewById(R.id.descText);
            name.setText(val);
        }
    }

}
