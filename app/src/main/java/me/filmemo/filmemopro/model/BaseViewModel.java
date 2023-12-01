package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import me.filmemo.filmemopro.async.TaskRunner;

public abstract class BaseViewModel extends AndroidViewModel {

    private final TaskRunner taskRunner = new TaskRunner();

    public BaseViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected void onCleared() {
        getTaskRunner().shutdown();
        super.onCleared();
    }

    @NonNull
    protected TaskRunner getTaskRunner() {
        return taskRunner;
    }
}
