package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.CameraCUDTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-28
 */
public class CameraModel extends AndroidViewModel {

    private LiveData<Camera> camera;
    private DB database;

    public CameraModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String cameraId) {
        if(camera == null) {
            if(StringUtil.isBlank(cameraId)) {
                camera = new MutableLiveData<>();
                Camera c = new Camera();
                ((MutableLiveData) camera).setValue(c);
            } else {
                camera = database.cameraDao().loadById(cameraId);
            }
        }
    }

    public LiveData<Camera> getCamera() {
        return camera;
    }

    public void saveCamera() {
        Camera cam = camera.getValue();
        if(cam != null) {
            if (StringUtil.isBlank(cam.getId())) {
                cam.setId(PrimaryKeyGenerator.nextKey());
                //todo Check deprecated method
                new CameraCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(cam);
            } else {
                new CameraCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(cam);
            }
        }
    }

}
