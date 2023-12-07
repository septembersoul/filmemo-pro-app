package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;

import me.filmemo.filmemopro.async.AbstractFileListLoaderTask;
import me.filmemo.filmemopro.async.BackupFileListLoaderTask;
import me.filmemo.filmemopro.util.StorageManager;

/**
 * View model for backup file list
 */
public class BackupListViewModel extends AbstractFileListViewModel {

    public BackupListViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected AbstractFileListLoaderTask createFileListLoader() {
        return new BackupFileListLoaderTask(new StorageManager(getApplication()));
    }
}
