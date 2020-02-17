package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-05-17.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.CameraCUDTask;
import me.filmemo.filmemopro.db.DB;

/**
 * @author The New Medical Product Server LLC
 */
public class CameraListViewModel extends AndroidViewModel {

    private final LiveData<List<Camera>> cameraList;

    private DB database;

    public CameraListViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
        cameraList = database.cameraDao().loadAll();
    }

    public LiveData<List<Camera>> getCameraList() {
        return cameraList;
    }

    public void deleteCamera(Camera camera) {
        new CameraCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(camera);
    }

}
