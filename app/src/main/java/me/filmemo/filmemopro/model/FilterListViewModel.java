package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-08-08.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.FilterTask;

/**
 * @author The New Medical Product Server LLC
 */
public class FilterListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Filter>> filterList;

    public FilterListViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Filter>> getFilterList() {
        if (filterList == null)
            filterList = getDatabase().filterDao().loadAll();
        return filterList;
    }

    /**
     * Removes filter from database.
     *
     * @param filter Filter entry
     * @param listener Background task listener
     */
    public void delete(Filter filter, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new FilterTask(getDatabase(), AbstractCudTask.Action.DELETE, new Filter[]{filter}),
                listener
        );
    }

}
