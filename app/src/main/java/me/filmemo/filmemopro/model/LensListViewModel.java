package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-07-31.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.db.LensTask;

/**
 * @author The New Medical Product Server LLC
 */
public class LensListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Lens>> lensList;

    public LensListViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Lens>> getLensList() {
        if (lensList == null)
            lensList = getDatabase().lensDao().loadAll();
        return lensList;
    }

    public void delete(Lens lens, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new LensTask(getDatabase(), AbstractCudTask.Action.DELETE, new Lens[]{lens}),
                listener
        );
    }

}
