package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-08-08.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.FilterCUDTask;

/**
 * @author The New Medical Product Server LLC
 */
public class FilterListViewModel extends AndroidViewModel {

    private final LiveData<List<Filter>> filterList;

    private DB database;

    public FilterListViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
        filterList = database.filterDao().loadAll();
    }

    public LiveData<List<Filter>> getFilterList() {
        return filterList;
    }

    public void delete(Filter filter) {
        new FilterCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(filter);
    }

}
