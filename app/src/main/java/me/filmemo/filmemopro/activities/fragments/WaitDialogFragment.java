package me.filmemo.filmemopro.activities.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import me.filmemo.filmemopro.R;

/**
 * @author Taras Kortunov 2019-03-06
 * @deprecated
 */
public class WaitDialogFragment extends DialogFragment {

    private int messageStringResource = R.string.dlg_please_wait;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        var builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.fragment_dialog_wait, null);
        builder.setView(view)
                .setCancelable(false);
        TextView message = view.findViewById(R.id.dialogMessage);
        message.setText(getResources().getString(messageStringResource));
        return builder.create();
    }



    public void setMessageStringResource(int messageStringResource) {
        this.messageStringResource = messageStringResource;
    }
}
