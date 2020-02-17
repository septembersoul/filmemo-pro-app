package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-12-10.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.FilmCUDTask;
import me.filmemo.filmemopro.db.FilmRoll;

/**
 * @author OneDX LLC
 */
public class FilmListViewModel extends AndroidViewModel {

    private final LiveData<List<FilmRoll>> list;

    private DB database;

    public FilmListViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
        list = database.filmRollDao().loadAll();
    }

    public LiveData<List<FilmRoll>> getList() {
        return list;
    }

    public void delete(FilmRoll object) {
        new FilmCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(object);
    }

}
