package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 13.04.2020.
 */

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.preference.PreferenceManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.PreferencesConstants;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelTemperatureDialogFragment extends DialogFragment {

    private final static String ARG_TEMPERATURE = "temp";
    private final static String DELIMITER = ".";

    private NumberPicker picker1;
    private NumberPicker picker2;
    private TemperatureSelectedListener listener;

    /**
     * The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it.
     */
    public interface TemperatureSelectedListener {
        void onTemperatureSelected(String value);
    }

    static Bundle createArgs(String temperature) {
        Bundle args = new Bundle();
        args.putString(ARG_TEMPERATURE, temperature);
        return args;
    }

    public static DevelTemperatureDialogFragment getInstance(String temperature) {
        DevelTemperatureDialogFragment instance = new DevelTemperatureDialogFragment();
        instance.setArguments(createArgs(temperature));
        return instance;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        var builder = new MaterialAlertDialogBuilder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_temperature_picker, null);

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());
        String scale = preferences.getString(getString(R.string.PREF_KEY_TEMP_SCALE), PreferencesConstants.TEMP_SCALE_CELSIUS);
        int tempMin = scale.equals(PreferencesConstants.TEMP_SCALE_CELSIUS) ? 0 : 32;
        int tempMax = scale.equals(PreferencesConstants.TEMP_SCALE_CELSIUS) ? 50 : 122;

        picker1 = view.findViewById(R.id.picker1);
        picker1.setMinValue(tempMin);
        picker1.setMaxValue(tempMax);

        picker2 = view.findViewById(R.id.picker2);
        picker2.setMinValue(0);
        picker2.setMaxValue(9);

        initUi(savedInstanceState);

        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> {
                    if (listener != null)
                        listener.onTemperatureSelected(selectedValue());
                })
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());
        return builder.create();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ARG_TEMPERATURE, selectedValue());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof TemperatureSelectedListener) {
            listener = (TemperatureSelectedListener) context;
        } else if (getParentFragment() instanceof TemperatureSelectedListener) {
            listener = (TemperatureSelectedListener) getParentFragment();
        } else {
            throw new ClassCastException("Calling context must implement TemperatureSelectedListener");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    /**
     * Returns formatted selected value.
     *
     * @return selected value
     */
    public String selectedValue() {
        int intPart = picker1.getValue();
        int fractionPart = picker2.getValue();
        return intPart + DELIMITER + fractionPart;
    }

    ////////////////////////////////////////////////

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
            String selectedValue = bundle.getString(ARG_TEMPERATURE);
            setSelectedValue(selectedValue);
        }
    }

    /**
     * Parses value string and updates pickers.
     *
     * @param value Time value
     */
    private void setSelectedValue(String value) {
        if(!StringUtil.isBlank(value)) {
            if(!value.contains(DELIMITER)) {
                picker1.setValue(parseInt(value));
                return;
            }
            String[] split = value.split("\\"+DELIMITER);
            if(split.length > 0) picker1.setValue(parseInt(split[0]));
            if(split.length > 1) picker2.setValue(parseInt(split[1]));
        }
    }

    private int parseInt(String val) {
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            //ignore
        }
        return  0;
    }

}
