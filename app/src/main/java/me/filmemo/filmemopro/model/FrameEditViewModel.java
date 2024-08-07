package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2019-02-27.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.Lens;

/**
 * View model for "Edit Frame" fragment.
 *
 * @author Taras Kortunov
 */
public class FrameEditViewModel extends AndroidViewModel {

    private final MutableLiveData<Frame> liveFrame = new MutableLiveData<>();
    private final LiveData<List<Camera>> cameras;
    private final LiveData<List<Lens>> lenses;
    private final LiveData<List<Filter>> filters;

    public FrameEditViewModel(@NonNull Application application) {
        super(application);
        DB database = DB.getDatabase(getApplication());
        cameras = database.cameraDao().loadAll();
        lenses = database.lensDao().loadAll();
        filters = database.filterDao().loadAll();
    }

    public MutableLiveData<Frame> getLiveFrame() {
        return liveFrame;
    }

    public void setFrame(Frame frame) {
        liveFrame.setValue(frame);
    }

    public LiveData<List<Camera>> getCameras() {
        return cameras;
    }

    public LiveData<List<Lens>> getLenses() {
        return lenses;
    }

    public LiveData<List<Filter>> getFilters() {
        return filters;
    }

}
