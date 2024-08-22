package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 11.11.2020.
 */

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;
import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.vo.FilmFilterData;

public class FilmFilterDialogFragment extends DialogFragment {

    public static final String ARG_RELEVANCE = "relevance";
    public static final String ARG_YEAR = "year";

    private FilmFilterDialogListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy", Locale.getDefault());
    private final List<String> yearPickerValues = new ArrayList<>();

    private NumberPicker yearPicker;
    private AutoCompleteTextView relevanceSpinner;

    public interface FilmFilterDialogListener {
        void onFilterApplied(FilmFilterData.Relevance relevance, String year);
    }

    static Bundle createArgs(FilmFilterData.Relevance relevance, String year) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_RELEVANCE, relevance);
        args.putString(ARG_YEAR, year);
        return args;
    }

    public static FilmFilterDialogFragment getInstance(FilmFilterData filterData) {
        FilmFilterDialogFragment instance = new FilmFilterDialogFragment();
        instance.setArguments(createArgs(filterData.getRelevance(), filterData.getYear()));
        return instance;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        var builder = new MaterialAlertDialogBuilder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_film_filter, null);

        createYearValues();

        String[] values = yearPickerValues.toArray(new String[0]);
        yearPicker = view.findViewById(R.id.pickerYear);
        yearPicker.setDisplayedValues(values);
        yearPicker.setMinValue(0);
        yearPicker.setMaxValue(yearPickerValues.size() - 1);

        List<String> relevanceValues = Arrays.asList(
                getResources().getString(R.string.film_relevance_all),
                getResources().getString(R.string.film_relevance_active),
                getResources().getString(R.string.film_relevance_archive)
        );
        relevanceSpinner = view.findViewById(R.id.relevanceAuto);
        ArrayAdapter<String> adapter =
                new NoFilterArrayAdapter<>(requireContext(), R.layout.spinner_text_view, relevanceValues);
        relevanceSpinner.setAdapter(adapter);

        initUi(savedInstanceState);

        builder.setView(view)
                .setNeutralButton(R.string.reset, (dialog, id) -> {
                    reset();
                    listener.onFilterApplied(selectedRelevance(), getSelectedYear());
                })
                .setPositiveButton(android.R.string.yes, (dialog, id) ->
                        listener.onFilterApplied(selectedRelevance(), getSelectedYear()))
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());
        return builder.create();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            listener = (FilmFilterDialogListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(requireActivity()
                    + " must implement FilmFilterDialogListener");
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(ARG_YEAR, getSelectedYear());
        outState.putSerializable(ARG_RELEVANCE, selectedRelevance());
        super.onSaveInstanceState(outState);
    }

    private void createYearValues() {
        yearPickerValues.add("----");
        String currentYear = dateFormat.format(new Date());
        int currentYearInt = Integer.parseInt(currentYear);
        for(int i = currentYearInt; i>=1990; i--) {
            yearPickerValues.add(String.valueOf(i));
        }
    }

    private void initUi(Bundle savedInstanceState) {
        // If saved state contains value, we take it.
        // If not, we take value from fragment's arguments.
        Bundle bundle = null;
        if(savedInstanceState != null) {
            bundle = savedInstanceState;
        } else {
            Bundle arguments = getArguments();
            if(arguments != null) bundle = arguments;
        }
        if(bundle != null) {
            FilmFilterData.Relevance relevance = (FilmFilterData.Relevance) bundle.getSerializable(ARG_RELEVANCE);
            String year = bundle.getString(ARG_YEAR);
            if(relevance != null) {
                //relevanceSpinner.setSelection(relevanceToPosition(relevance));
                relevanceSpinner.setText(relevanceToString(relevance));
            }
            if(!StringUtil.isBlank(year)) {
                setSelectedYear(year);
            }
        }
    }

    private void reset() {
        yearPicker.setValue(0);
        relevanceSpinner.setText(relevanceToString(FilmFilterData.Relevance.ACTIVE));
    }

    private void setSelectedYear(String year) {
        int i = yearPickerValues.indexOf(year);
        if(i > -1) yearPicker.setValue(i);
    }

    private String getSelectedYear() {
        int value = yearPicker.getValue();
        if(value == 0) return "";
        return yearPickerValues.get(value);
    }

//    private int relevanceToPosition(FilmFilterData.Relevance relevance) {
//        switch (relevance) {
//            case ACTIVE:
//                return 1;
//            case ARCHIVE:
//                return 2;
//            default:
//                return 0;
//        }
//    }

    private String relevanceToString(FilmFilterData.Relevance relevance) {
        var resources = getResources();
        switch (relevance) {
            case ACTIVE:
                return resources.getString(R.string.film_relevance_active);
            case ARCHIVE:
                return resources.getString(R.string.film_relevance_archive);
            default:
                return resources.getString(R.string.film_relevance_all);
        }
    }

    private FilmFilterData.Relevance stringToRelevance(String string) {
        var resources = getResources();
        if (resources.getString(R.string.film_relevance_active).equals(string)) {
            return FilmFilterData.Relevance.ACTIVE;
        } else if (resources.getString(R.string.film_relevance_archive).equals(string)) {
            return FilmFilterData.Relevance.ARCHIVE;
        } else if (resources.getString(R.string.film_relevance_all).equals(string)) {
            return FilmFilterData.Relevance.ALL;
        }
        throw new IllegalArgumentException("Unknown string value");
    }

    private FilmFilterData.Relevance selectedRelevance() {
        return stringToRelevance(relevanceSpinner.getText().toString());
    }

}
