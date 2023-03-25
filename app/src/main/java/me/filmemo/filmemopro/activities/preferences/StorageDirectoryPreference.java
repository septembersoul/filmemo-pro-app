package me.filmemo.filmemopro.activities.preferences;
/*
 * Created by Taras Kortunov on 25.02.2023.
 */

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;

public class StorageDirectoryPreference extends Preference {

    public interface ClickListener {
        void call();
    }

    private ClickListener callback;

    public StorageDirectoryPreference(@NonNull Context context) {
        super(context);
    }

    public StorageDirectoryPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void setOnClickListener(ClickListener callback) {
        this.callback = callback;
    }

//    @Override
//    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
//        super.onBindViewHolder(holder);
//    }

    @Override
    protected void onClick() {
        super.onClick();
        if(callback != null)
            callback.call();
    }
}
