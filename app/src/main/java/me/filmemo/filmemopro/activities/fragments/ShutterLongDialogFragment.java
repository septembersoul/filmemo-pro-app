package me.filmemo.filmemopro.activities.fragments;


import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Dialog fragment for long shutter speed picker.
 * Provides 3 pickers: for hours, minutes and seconds.
 *
 * @author Taras Kortunov 2019-06-26
 */
public class ShutterLongDialogFragment extends AbstractShutterPickerDialogFragment {

    /**
     * The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it.
     */
    public interface ShutterLongDialogListener {
        void onShutterSelected(ShutterLongDialogFragment dialog);
    }

    private static final String TIME_DELIMITER = ":";
    private ShutterLongDialogListener listener;
    private NumberPicker hourPicker;
    private NumberPicker minutePicker;
    private NumberPicker secondPicker;

    private List<String> minuteValues;
    private List<String> secondValues;

    public static ShutterLongDialogFragment getInstance(String selectedShutter) {
        ShutterLongDialogFragment instance = new ShutterLongDialogFragment();
        instance.setArguments(createArgs(selectedShutter));
        return instance;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        var builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_shutter_long, null);

        minuteValues = timeDisplayedValues(false);
        secondValues = timeDisplayedValues(true);

        hourPicker = view.findViewById(R.id.pickerHour);
        hourPicker.setMinValue(0);
        hourPicker.setMaxValue(23);

        minutePicker = view.findViewById(R.id.pickerMinute);
        minutePicker.setDisplayedValues(minuteValues.toArray(new String[0]));
        minutePicker.setMinValue(0);
        minutePicker.setMaxValue(59);

        secondPicker = view.findViewById(R.id.pickerSecond);
        secondPicker.setMinValue(0);
        secondPicker.setMaxValue(59);
        secondPicker.setDisplayedValues(secondValues.toArray(new String[0]));

        initUi(savedInstanceState);

        final ShutterLongDialogFragment tthis = this;
        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> listener.onShutterSelected(tthis))
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());
        return builder.create();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            listener = (ShutterLongDialogListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity().toString()
                    + " must implement ShutterLongDialogListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    /**
     * {@inheritDoc}
     */
    public String selectedShutterSpeed() {
        String speed = "";
        int hours = hourPicker.getValue();
        if (hours > 0) {
            speed += hours + TIME_DELIMITER;
        }

        int minutesIndex = minutePicker.getValue();
        if(!StringUtil.isBlank(speed) || minutesIndex > 0) {
            speed += minuteValues.get(minutesIndex) + TIME_DELIMITER;
        }

        speed += secondValues.get(secondPicker.getValue());

        return speed;
    }

    ////////////////////////////////////////////////////////

    /**
     * {@inheritDoc}
     */
    protected void setShutterSpeed(String speed) {
        parseShutterString(speed);
    }

    /**
     * Parses shutter speed string and populates values in time pickers.
     *
     * @param shutterSpeed Shutter speed value
     */
    private void parseShutterString(String shutterSpeed) {
        if(!StringUtil.isBlank(shutterSpeed)) {
            if(!shutterSpeed.contains(TIME_DELIMITER)) {
                updateSecondPicker(shutterSpeed);
                return;
            }
            String[] split = shutterSpeed.split(TIME_DELIMITER);
            int hourIndex = 0, minuteIndex = 0, secondIndex = 0;
            if(split.length == 2) {
                secondIndex = 1;
            } else if (split.length == 3) {
                minuteIndex = 1;
                secondIndex = 2;
            }
            updateHourPicker(split[hourIndex]);
            updateMinutePicker(split[minuteIndex]);
            updateSecondPicker(split[secondIndex]);
        }
    }

    private void updateSecondPicker(String val) {
        if(!StringUtil.isBlank(val)) {
            val = val.trim();
            int pos = secondValues.indexOf(val);
            if(pos > -1) {
                secondPicker.setValue(pos);
            }
        }
    }

    private void updateMinutePicker(String val) {
        if(!StringUtil.isBlank(val)) {
            val = val.trim();
            int pos = minuteValues.indexOf(val);
            if(pos > -1) {
                minutePicker.setValue(pos);
            }
        }
    }

    private void updateHourPicker(String val) {
        if(!StringUtil.isBlank(val)) {
            try {
                int pos = Integer.parseInt(val);
                if(pos > -1) {
                    hourPicker.setValue(pos);
                }
            } catch (Exception ex) {
                // ignore
            }
        }
    }

    /**
     * Prepares value lists for minute and second number pickers.
     *
     * @param forSeconds If TRUE, value will have <code>"</code> suffix and <code>'</code> otherwise
     * @return Time value list
     */
    private List<String> timeDisplayedValues(boolean forSeconds) {
        List<String> vals = new ArrayList<>();
        String suffix;
        if(forSeconds) {
            suffix = "\"";
        } else {
            suffix = "'";
        }
        for(int i=0; i<60; i++) {
            vals.add(i+suffix);
        }
        return vals;
    }

}
