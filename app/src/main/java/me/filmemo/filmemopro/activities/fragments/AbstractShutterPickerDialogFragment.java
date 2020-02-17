package me.filmemo.filmemopro.activities.fragments;

import android.os.Bundle;

import androidx.fragment.app.DialogFragment;

import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-06-26
 */
public abstract class AbstractShutterPickerDialogFragment extends DialogFragment {

    protected static String ARG_SHUTTER = "shutter";

    protected static Bundle createArgs(String selectedShutter) {
        if(!StringUtil.isBlank(selectedShutter)) {
            Bundle args = new Bundle();
            args.putString(ARG_SHUTTER, selectedShutter);
            return args;
        }
        return null;
    }

    /**
     * Returns selected shutter speed.
     *
     * @return shutter speed
     */
    public abstract String selectedShutterSpeed();

    /**
     * Sets selected shutter speed for pickers.
     *
     * @param speed Shutter speed value
     */
    protected abstract void setShutterSpeed(String speed);

    protected void initUi(Bundle savedInstanceState) {
        // If saved state contains shutter value, we take it.
        // If not, we take value from fragment's arguments.
        Bundle bundle = null;
        if(savedInstanceState != null) {
            bundle = savedInstanceState;
        } else {
            Bundle arguments = getArguments();
            if(arguments != null) bundle = arguments;
        }
        if(bundle != null) {
            String selectedShutter = bundle.getString(ARG_SHUTTER);
            if (!StringUtil.isBlank(selectedShutter)) {
                setShutterSpeed(selectedShutter);
            }
        }
    }

}
