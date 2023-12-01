package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.content.Context;
import android.widget.Toast;

import me.filmemo.filmemopro.R;

public class DefaultDataRemoveTaskListener implements TaskRunner.TaskListener<Void> {

    private final Context context;

    public DefaultDataRemoveTaskListener(Context context) {
        this.context = context;
    }

    @Override
    public void onPreExecute() {}

    @Override
    public void onComplete(Void ___) {
        Toast.makeText(context, R.string.mess_data_removed, Toast.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onError(Throwable exception) {
        String mess = context.getString(R.string.mess_data_save_error)
                + ": " + exception.getMessage();
        Toast.makeText(context, mess, Toast.LENGTH_LONG).show();
    }

}
