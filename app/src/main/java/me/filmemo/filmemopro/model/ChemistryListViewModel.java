package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2020-02-21.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.ChemistryCUDTask;
import me.filmemo.filmemopro.db.DB;

/**
 * View model for chemistry list activity.
 */
public class ChemistryListViewModel extends AndroidViewModel {

    private final LiveData<List<Chemistry>> list;
    private final DB database;

    public ChemistryListViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
        list = database.chemistryDao().loadAll();
    }

    public LiveData<List<Chemistry>> getList() {
        return list;
    }

    public void delete(Chemistry item) {
        new ChemistryCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(item);
    }
}
