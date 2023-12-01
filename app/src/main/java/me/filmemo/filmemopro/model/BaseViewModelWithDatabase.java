package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.app.Application;

import androidx.annotation.NonNull;

import me.filmemo.filmemopro.db.DB;

public abstract class BaseViewModelWithDatabase extends BaseViewModel {

    private final DB database;

    public BaseViewModelWithDatabase(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    @NonNull
    protected DB getDatabase() {
        return database;
    }
}
