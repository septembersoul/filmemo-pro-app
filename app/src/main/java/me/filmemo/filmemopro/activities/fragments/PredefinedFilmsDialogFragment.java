package me.filmemo.filmemopro.activities.fragments;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.PredefinedFilmItem;
import me.filmemo.filmemopro.util.PredefinedFilms;

/**
 * @author Taras Kortunov 2019-08-15
 */
public class PredefinedFilmsDialogFragment extends DialogFragment {

    /**
     * The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it.
     */
    public interface PredefinedFilmsDialogListener {
        void onFilmSelected(String brand, PredefinedFilmItem film);
    }

//    private static final String STATE_KEY_BRAND_POSITION = "bp";
    private PredefinedFilmsDialogListener listener;
    private Spinner filmSpinner;
    private Spinner brandSpinner;

    public static PredefinedFilmsDialogFragment getInstance() {
        return new PredefinedFilmsDialogFragment();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
//        if(savedInstanceState != null) {
//            selectedBrandPosition = (int) savedInstanceState.get(STATE_KEY_BRAND_POSITION);
//        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_predefined_films, null);

        filmSpinner = view.findViewById(R.id.selectFilm);
        brandSpinner = view.findViewById(R.id.selectBrand);

        PredefinedFilms filmLib = PredefinedFilms.getInstance(getResources());

        List<String> brands = filmLib.brands();
        ArrayAdapter<CharSequence> adapter =
                new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, brands);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        brandSpinner.setAdapter(adapter);

//        String firstBrand = brands.get(0);
//        int position = brandSpinner.getSelectedItemPosition();
//        String selectedBrand = brands.get(position);
//        List<PredefinedFilmItem> films = filmLib.filmsForBrand(selectedBrand);
//        filmSpinner.setAdapter(createFilmAdapter(films));

        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> listener.onFilmSelected(getSelectedBrand(), getSelectedFilm()))
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());

        brandSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String b = brands.get(position);
                List<PredefinedFilmItem> f = filmLib.filmsForBrand(b);
                filmSpinner.setAdapter(createFilmAdapter(f));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

//        filmSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                int dummy = 0;
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {
//
//            }
//        });

        return builder.create();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            listener = (PredefinedFilmsDialogListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity().toString()
                    + " must implement PredefinedFilmsDialogListener");
        }
    }

//    @Override
//    public void onSaveInstanceState(@NonNull Bundle outState) {
//        super.onSaveInstanceState(outState);
//        outState.putInt(STATE_KEY_BRAND_POSITION, filmSpinner.getSelectedItemPosition());
//    }

    private ArrayAdapter<CharSequence> createFilmAdapter(List<PredefinedFilmItem> films) {
        ArrayAdapter<CharSequence> adapter2 =
                new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, films);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter2;
    }

    private String getSelectedBrand() {
        return brandSpinner.getSelectedItem().toString();
    }

    private PredefinedFilmItem getSelectedFilm() {
        return (PredefinedFilmItem) filmSpinner.getSelectedItem();
    }

}
