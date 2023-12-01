package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-05-17.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.CameraTask;

/**
 * View model for camera list activity
 */
public class CameraListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Camera>> cameraList;

    public CameraListViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Camera>> getCameraList() {
        if (cameraList == null)
            cameraList = getDatabase().cameraDao().loadAll();
        return cameraList;
    }

    public void deleteCamera(Camera camera) {
        deleteCamera(camera, null);
    }

    public void deleteCamera(Camera camera, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new CameraTask(getDatabase(), AbstractCudTask.Action.DELETE, new Camera[]{camera}),
                listener
        );
    }

}
