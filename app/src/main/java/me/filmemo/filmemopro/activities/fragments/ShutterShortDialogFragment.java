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
import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.R;

/**
 * Dialog fragment for short shutter speed picker.
 *
 * @author Taras Kortunov 2019-06-25
 */
public class ShutterShortDialogFragment extends AbstractShutterPickerDialogFragment {

    /**
     * The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it.
     */
    public interface ShutterShortDialogListener {
        void onShutterSelected(ShutterShortDialogFragment dialog);
    }

    /**
     * Default selected shutter speed (1/500)
     */
    private static final int DEFAULT_INDEX = 10;

    private ShutterShortDialogListener listener;
    private NumberPicker shutterPicker;
    private String[] speeds;
    private List<String> speedsList;

    public static ShutterShortDialogFragment getInstance(String selectedShutter) {
        ShutterShortDialogFragment instance = new ShutterShortDialogFragment();
        instance.setArguments(createArgs(selectedShutter));
        return instance;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        // Use the Builder class for convenient dialog construction
        var builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_shutter_short, null);

        speeds = getResources().getStringArray(R.array.shuttersShort);
        speedsList = Arrays.asList(speeds);

        shutterPicker = view.findViewById(R.id.shutterPicker);
        shutterPicker.setDisplayedValues(prepareDisplayedValues().toArray(new String[0]));
        shutterPicker.setMinValue(0);
        shutterPicker.setMaxValue(speeds.length - 1);

        shutterPicker.setValue(DEFAULT_INDEX);

        initUi(savedInstanceState);

        final ShutterShortDialogFragment tthis = this;
        builder.setView(view)
                .setPositiveButton(R.string.select, (dialog, id) -> listener.onShutterSelected(tthis))
                .setNegativeButton(android.R.string.cancel, (dialog, id) -> dismiss());
        return builder.create();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that the host activity implements the callback interface
        try {
            // Instantiate the NoticeDialogListener so we can send events to the host
            listener = (ShutterShortDialogListener) context;
        } catch (ClassCastException e) {
            // The activity doesn't implement the interface, throw exception
            throw new ClassCastException(getActivity().toString()
                    + " must implement ShutterShortDialogListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ARG_SHUTTER, selectedShutterSpeed());
    }

    /**
     * {@inheritDoc}
     */
    public String selectedShutterSpeed() {
        if(shutterPicker != null && speeds != null) {
            return speeds[shutterPicker.getValue()];
        }
        return "";
    }

    ///////////////////////////////////////////////

    /**
     * {@inheritDoc}
     */
    protected void setShutterSpeed(String speed) {
        if(speedsList != null) {
            int selectedIndex = speedsList.indexOf(speed);
            if(selectedIndex > -1) {
                shutterPicker.setValue(selectedIndex);
            }
        }
    }

    /**
     * Number picker has issues with strings like 1/1000, 1/10, 1/100. setValue() method shows wrong string.
     * So we have to add additional character at the end of string.
     * @return Displayed values for number picker
     */
    private List<String> prepareDisplayedValues() {
        List<String> dv = new ArrayList<>();
        for (String speed : speeds) {
            if (speed.endsWith("\"")) {
                dv.add(speed);
            } else {
                dv.add(speed + "\"");
            }
        }
        return dv;
    }

}
