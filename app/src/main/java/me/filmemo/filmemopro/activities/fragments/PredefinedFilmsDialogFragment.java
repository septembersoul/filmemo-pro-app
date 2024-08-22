package me.filmemo.filmemopro.activities.fragments;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Objects;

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

    public static final String STATE_BRAND = "brand";
    public static final String STATE_FILM = "film";

    //    private static final String STATE_KEY_BRAND_POSITION = "bp";
    private PredefinedFilmsDialogListener onSelectedListener;
    private TextInputLayout filmInput;
    private TextInputLayout brandInput;

    private String selectedBrand = "";
    private PredefinedFilmItem selectedFilm;
    private PredefinedFilms filmLib;

    public static PredefinedFilmsDialogFragment getInstance() {
        return new PredefinedFilmsDialogFragment();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        var builder = new MaterialAlertDialogBuilder(requireActivity());

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_predefined_films, null);

        filmInput = view.findViewById(R.id.selectFilm);
        brandInput = view.findViewById(R.id.selectBrand);
        filmLib = PredefinedFilms.getInstance(getResources());

        restoreState(savedInstanceState);
        List<String> brands = filmLib.brands();

        ArrayAdapter<String> brandAdapter =
                new ArrayAdapter<>(requireContext(), R.layout.spinner_text_view_dialog, brands);
        var brandClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new MaterialAlertDialogBuilder(requireContext())
                        //.setTitle(getResources().getString(R.string.dlg_select_film_brand))
                        .setNeutralButton(android.R.string.no, null)
                        .setSingleChoiceItems(brandAdapter, 0, (dialog, position) -> {
                            var brand = brandAdapter.getItem(position);
                            selectBrand(brand);
                            selectFirstFilmForBrand(brand);
                            dialog.dismiss();
                        })
                        .show();
            }
        };
        Objects.requireNonNull(brandInput.getEditText()).setOnClickListener(brandClickListener);
        brandInput.setEndIconOnClickListener(brandClickListener);

        var filmClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayAdapter<PredefinedFilmItem> typeAdapter =
                        new ArrayAdapter<>(requireContext(), R.layout.spinner_text_view_dialog,
                                filmLib.filmsForBrand(selectedBrand));
                new MaterialAlertDialogBuilder(requireContext())
                        //.setTitle(getResources().getString(R.string.dlg_select_film_type))
                        .setNeutralButton(android.R.string.no, null)
                        .setSingleChoiceItems(typeAdapter, 0, (dialog, position) -> {
                            selectFilm(Objects.requireNonNull(typeAdapter.getItem(position)));
                            dialog.dismiss();
                        })
                        .show();
            }
        };
        Objects.requireNonNull(filmInput.getEditText()).setOnClickListener(filmClickListener);
        filmInput.setEndIconOnClickListener(filmClickListener);

        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> {
                    if (onSelectedListener != null)
                        onSelectedListener.onFilmSelected(selectedBrand, selectedFilm);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());

        return builder.create();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_BRAND, selectedBrand);
        outState.putSerializable(STATE_FILM, selectedFilm);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Fragment parentFragment = getParentFragment();
        if (context instanceof PredefinedFilmsDialogListener) {
            onSelectedListener = (PredefinedFilmsDialogListener) context;
        } else if (parentFragment instanceof PredefinedFilmsDialogListener) {
            onSelectedListener = (PredefinedFilmsDialogListener) parentFragment;
        } else {
            throw new ClassCastException("Calling context must implement " + PredefinedFilmsDialogListener.class + " interface");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        onSelectedListener = null;
    }

    //////////////////////////////////////////

    private void restoreState(Bundle state) {
        if (state != null) {
            selectBrand(state.getString(STATE_BRAND));
            selectFilm((PredefinedFilmItem) Objects.requireNonNull(state.getSerializable(STATE_FILM)));
        } else {
            List<String> brands = filmLib.brands();
            selectBrand(brands.get(0));
            selectFirstFilmForBrand(brands.get(0));
        }
    }

    private void selectFirstFilmForBrand(String brand) {
        var defaultFilm = filmLib.filmsForBrand(brand).get(0);
        filmInput.getEditText().setText(defaultFilm.toString());
        selectedFilm = defaultFilm;
    }

    private void selectBrand(String brand) {
        brandInput.getEditText().setText(brand);
        selectedBrand = brand;
    }

    private void selectFilm(PredefinedFilmItem filmItem) {
        filmInput.getEditText().setText(filmItem.toString());
        selectedFilm = filmItem;
    }

}
