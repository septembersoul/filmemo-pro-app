package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2019-01-11.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.TimeZone;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.FilmCUDTask;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author OneDX LLC
 */
public class FilmEditViewModel extends AndroidViewModel {

    private final DB database;
    private final LiveData<List<Camera>> cameraList;
    private LiveData<FilmRoll> liveFilm;
    private List<String> filmTypes;

    public FilmEditViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
        cameraList = database.cameraDao().loadAll();
    }

    public void init(String filmId) {
        if(liveFilm == null) {
            if (StringUtil.isBlank(filmId)) {
                FilmRoll film = new FilmRoll();
                film.setCreated(System.currentTimeMillis());
                film.setTimeZoneId(TimeZone.getDefault().getID());
                liveFilm = new MutableLiveData<>();
                ((MutableLiveData<FilmRoll>) liveFilm).setValue(film);
            } else {
                liveFilm = database.filmRollDao().loadById(filmId);
            }
        }
    }

    public int getCameraSelection() {
        FilmRoll film = liveFilm.getValue();
        List<String> cameras = DataUtil.collectTitles(cameraList.getValue());
        if(film != null && !cameras.isEmpty() && !StringUtil.isBlank(film.getCamera()) ) {
            int index = cameras.indexOf(film.getCamera());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setCameraSelection(int index) {
        FilmRoll film = liveFilm.getValue();
        List<String> cameras = DataUtil.collectTitles(cameraList.getValue());
        String selectedCamera = cameras.get(index);
        if(film != null) {
            if (film.getCamera().equals(selectedCamera)) {
                return;
            }
            film.setCamera(selectedCamera);
        }
    }

    public int getTypeSelection() {
        FilmRoll film = liveFilm.getValue();
        if(film != null && !filmTypes.isEmpty() && !StringUtil.isBlank(film.getType()) ) {
            int index = filmTypes.indexOf(film.getType());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setTypeSelection(int index) {
        FilmRoll film = liveFilm.getValue();
        String selectedType = filmTypes.get(index);
        if(film != null) {
            if (film.getType().equals(selectedType)) {
                return;
            }
            film.setType(selectedType);
        }
    }

    public LiveData<List<Camera>> getCameraList() {
        return cameraList;
    }

    public LiveData<FilmRoll> getLiveFilm() {
        return liveFilm;
    }

    public List<String> getFilmTypes() {
        return filmTypes;
    }

    public void setFilmTypes(List<String> filmTypes) {
        this.filmTypes = filmTypes;
    }

    public void add(FilmRoll object) {
        object.setId(PrimaryKeyGenerator.nextKey());
        new FilmCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(object);
    }

    public void updateOrCreateFilm() {
        FilmRoll film = liveFilm.getValue();
        if(film != null) {
            if (StringUtil.isBlank(film.getId())) {
                add(film);
            } else {
                update(film);
            }
        }
    }

    public void update(FilmRoll object) {
        new FilmCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(object);
    }

}
