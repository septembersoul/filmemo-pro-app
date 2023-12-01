package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2020-02-21.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.ChemistryTask;

/**
 * View model for chemistry list activity.
 */
public class ChemistryListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Chemistry>> list;

    public ChemistryListViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Chemistry>> getList() {
        if (list == null) list = getDatabase().chemistryDao().loadAll();
        return list;
    }

    public void delete(Chemistry item, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new ChemistryTask(getDatabase(), AbstractCudTask.Action.DELETE, new Chemistry[]{item}),
                listener
        );
    }
}
