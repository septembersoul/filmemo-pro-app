package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;

import me.filmemo.filmemopro.async.AbstractFileListLoader;
import me.filmemo.filmemopro.async.BackupFileListLoader;

/**
 * View model for backup file list
 */
public class BackupListViewModel extends AbstractFileListViewModel {

    public BackupListViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected AbstractFileListLoader createFileListLoader() {
        return new BackupFileListLoader(getApplication().getApplicationContext());
    }
}
