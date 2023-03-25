package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.app.Application;

import androidx.annotation.NonNull;

import me.filmemo.filmemopro.async.AbstractFileListLoader;
import me.filmemo.filmemopro.async.ExportFileListLoader;

/**
 * View model for exported file list.
 */
public class ExportFileListViewModel extends AbstractFileListViewModel {

    public ExportFileListViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected AbstractFileListLoader createFileListLoader() {
        return new ExportFileListLoader(getApplication().getApplicationContext());
    }

}
