package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 04.04.2020.
 */

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelTimePickerDialogFragment extends DialogFragment {

    private static final String ARG_TIME = "time";
    private static final String ARG_BUTTON = "buttonId";
    private static final String TIME_DELIMITER = ":";

    private NumberPicker minutePicker;
    private NumberPicker secondPicker;
    private int buttonId = -1;
    private DevelTimePickerDialogListener listener;

    private final List<String> timeValues = new ArrayList<>();

    /**
     * The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it.
     */
    public interface DevelTimePickerDialogListener {
        void onTimeSelected(String time, int buttonId);
    }

    static Bundle createArgs(String selectedTime, int buttonId) {
        Bundle args = new Bundle();
        args.putString(ARG_TIME, selectedTime);
        args.putInt(ARG_BUTTON, buttonId);
        return args;
    }

    public static DevelTimePickerDialogFragment getInstance(String selectedTime, int buttonId) {
        DevelTimePickerDialogFragment instance = new DevelTimePickerDialogFragment();
        instance.setArguments(createArgs(selectedTime, buttonId));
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
        View view = inflater.inflate(R.layout.dialog_devel_time_picker, null);

        prepareTimeValues();

        String[] values = timeValues.toArray(new String[0]);
        minutePicker = view.findViewById(R.id.pickerMinute);
        minutePicker.setDisplayedValues(values);
        minutePicker.setMinValue(0);
        minutePicker.setMaxValue(59);

        secondPicker = view.findViewById(R.id.pickerSecond);
        secondPicker.setMinValue(0);
        secondPicker.setMaxValue(59);
        secondPicker.setDisplayedValues(values);

        initUi(savedInstanceState);

        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> {
                    if (listener != null)
                        listener.onTimeSelected(selectedTime(), buttonId);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());
        return builder.create();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ARG_BUTTON, buttonId);
        outState.putString(ARG_TIME, selectedTime());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof DevelTimePickerDialogListener) {
            listener = (DevelTimePickerDialogListener) context;
        } else if (getParentFragment() instanceof DevelTimePickerDialogListener) {
            listener = (DevelTimePickerDialogListener) getParentFragment();
        } else {
            throw new ClassCastException("Calling context must implement DevelTimePickerDialogListener");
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
     * Returns selected time.
     *
     * @return selected time
     */
    public String selectedTime() {
        String time = "";
        int minutesIndex = minutePicker.getValue();
        if(!StringUtil.isBlank(time) || minutesIndex > -1) {
            time += timeValues.get(minutesIndex) + TIME_DELIMITER;
        }
        time += timeValues.get(secondPicker.getValue());

        return time;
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
            String selectedValue = bundle.getString(ARG_TIME);
            setTime(selectedValue);
            buttonId = bundle.getInt(ARG_BUTTON);
        }
    }

    private void prepareTimeValues() {
        DecimalFormat df = new DecimalFormat("00");
        int end = 59;
        for (int i=0; i<=end; i++) {
            timeValues.add(df.format(i));
        }
    }

    /**
     * Parses time string and populates values in time pickers.
     *
     * @param time Time value
     */
    private void setTime(String time) {
        if(!StringUtil.isBlank(time)) {
            if(!time.contains(TIME_DELIMITER)) {
                updatePicker(time, secondPicker);
                return;
            }
            String[] split = time.split(TIME_DELIMITER);
            int minuteIndex = 0, secondIndex = 0;
            if(split.length == 2) {
                secondIndex = 1;
            }

            updatePicker(split[minuteIndex], minutePicker);
            updatePicker(split[secondIndex], secondPicker);
        }
    }

    private void updatePicker(String val, NumberPicker picker) {
        if(!StringUtil.isBlank(val)) {
            val = val.trim();
            int pos = timeValues.indexOf(val);
            if(pos > -1) {
                picker.setValue(pos);
            }
        }
    }


}
