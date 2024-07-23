package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2019-01-11.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.TimeZone;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.FilmRollTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author OneDX LLC
 */
public class FilmEditViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Camera>> cameraList;
    private LiveData<FilmRoll> liveFilm;
    //private List<String> filmTypes;

    public FilmEditViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String filmId) {
        cameraList = getDatabase().cameraDao().loadAll();
        if(liveFilm == null) {
            if (StringUtil.isBlank(filmId)) {
                FilmRoll film = new FilmRoll();
                film.setCreated(System.currentTimeMillis());
                film.setTimeZoneId(TimeZone.getDefault().getID());
                liveFilm = new MutableLiveData<>();
                ((MutableLiveData<FilmRoll>) liveFilm).setValue(film);
            } else {
                liveFilm = getDatabase().filmRollDao().loadById(filmId);
            }
        }
    }

//    public int getCameraSelection() {
//        FilmRoll film = liveFilm.getValue();
//        List<String> cameras = DataUtil.collectTitles(cameraList.getValue());
//        if(film != null && !cameras.isEmpty() && !StringUtil.isBlank(film.getCamera()) ) {
//            int index = cameras.indexOf(film.getCamera());
//            return index > -1 ? index : 0;
//        }
//        return 0;
//    }
//
//    public void setCameraSelection(int index) {
//        FilmRoll film = liveFilm.getValue();
//        List<String> cameras = DataUtil.collectTitles(cameraList.getValue());
//        String selectedCamera = cameras.get(index);
//        if(film != null) {
//            if (film.getCamera().equals(selectedCamera)) {
//                return;
//            }
//            film.setCamera(selectedCamera);
//        }
//    }

//    public int getTypeSelection() {
//        FilmRoll film = liveFilm.getValue();
//        if(film != null && !filmTypes.isEmpty() && !StringUtil.isBlank(film.getType()) ) {
//            int index = filmTypes.indexOf(film.getType());
//            return index > -1 ? index : 0;
//        }
//        return 0;
//    }
//
//    public void setTypeSelection(int index) {
//        FilmRoll film = liveFilm.getValue();
//        String selectedType = filmTypes.get(index);
//        if(film != null) {
//            if (film.getType().equals(selectedType)) {
//                return;
//            }
//            film.setType(selectedType);
//        }
//    }

    public LiveData<List<Camera>> getCameraList() {
        return cameraList;
    }

    public LiveData<FilmRoll> getLiveFilm() {
        return liveFilm;
    }

//    public void setFilmTypes(List<String> filmTypes) {
//        this.filmTypes = filmTypes;
//    }

    public void updateOrCreateFilm(TaskRunner.TaskListener<Void> listener) {
        FilmRoll film = liveFilm.getValue();
        if(film != null) {
            if (StringUtil.isBlank(film.getId())) {
                add(film, listener);
            } else {
                update(film, listener);
            }
        }
    }

    public void add(FilmRoll object, TaskRunner.TaskListener<Void> listener) {
        object.setId(PrimaryKeyGenerator.nextKey());
        getTaskRunner().executeAsync(
                new FilmRollTask(getDatabase(), AbstractCudTask.Action.CREATE, new FilmRoll[]{object}),
                listener
        );
    }

    public void update(FilmRoll object, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new FilmRollTask(getDatabase(), AbstractCudTask.Action.UPDATE, new FilmRoll[]{object}),
                listener
        );
    }

}
