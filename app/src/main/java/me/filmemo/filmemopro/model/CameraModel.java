package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.CameraTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-28
 */
public class CameraModel extends BaseViewModelWithDatabase implements INameDescriptionModel {

    private LiveData<Camera> camera;

    public CameraModel(@NonNull Application application) {
        super(application);
    }

    public void init(String cameraId) {
        if(camera == null) {
            if(StringUtil.isBlank(cameraId)) {
                camera = new MutableLiveData<>();
                Camera c = new Camera();
                ((MutableLiveData) camera).setValue(c);
            } else {
                camera = getDatabase().cameraDao().loadById(cameraId);
            }
        }
    }

    public LiveData<Camera> getCamera() {
        return camera;
    }

    public void saveCamera(TaskRunner.TaskListener<Void> listener) {
        Camera cam = camera.getValue();
        if(cam != null) {
            AbstractCudTask.Action action;
            if (StringUtil.isBlank(cam.getId())) {
                cam.setId(PrimaryKeyGenerator.nextKey());
                action = AbstractCudTask.Action.CREATE;
            } else {
                action = AbstractCudTask.Action.UPDATE;
            }
            getTaskRunner().executeAsync(
                    new CameraTask(getDatabase(), action, new Camera[]{cam}),
                    listener
            );
        }
    }

    @Override
    public String getName() {
        Camera camera = getCamera().getValue();
        if (camera != null) {
            return camera.getTitle();
        }
        return "";
    }

    @Override
    public void setName(String name) {
        Camera camera = getCamera().getValue();
        if (camera != null) {
            camera.setTitle(name);
        }
    }

    @Override
    public String getDescription() {
        Camera camera = getCamera().getValue();
        if (camera != null) {
            return camera.getDescription();
        }
        return "";
    }

    @Override
    public void setDescription(String description) {
        Camera camera = getCamera().getValue();
        if (camera != null) {
            camera.setDescription(description);
        }
    }
}
