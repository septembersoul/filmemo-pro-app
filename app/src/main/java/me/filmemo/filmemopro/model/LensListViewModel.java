package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-07-31.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.db.LensCUDTask;

/**
 * @author The New Medical Product Server LLC
 */
public class LensListViewModel extends AndroidViewModel {

    private final LiveData<List<Lens>> lensList;

    private DB database;

    public LensListViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
        lensList = database.lensDao().loadAll();
    }

    public LiveData<List<Lens>> getLensList() {
        return lensList;
    }

    public void delete(Lens lens) {
        new LensCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(lens);
    }

}
