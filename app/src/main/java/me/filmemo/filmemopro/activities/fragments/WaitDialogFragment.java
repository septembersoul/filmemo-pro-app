package me.filmemo.filmemopro.activities.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import me.filmemo.filmemopro.R;

/**
 * @author Taras Kortunov 2019-03-06
 */
public class WaitDialogFragment extends DialogFragment {

    private int messageStringResource = R.string.dlg_please_wait;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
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
