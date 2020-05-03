package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 03.05.2020.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.FilmRoll;

public class DevelopmentInfoViewModel extends AndroidViewModel {

    private final DB database;
    private LiveData<FilmRoll> filmRollLiveData;
    private LiveData<DevelopmentInfo> developmentInfoLiveData;

    public DevelopmentInfoViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String filmId) {
        if(filmRollLiveData == null) {
            filmRollLiveData = database.filmRollDao().loadById(filmId);
            developmentInfoLiveData = database.developmentInfoDao().forFilm(filmId);
        }
    }

    public LiveData<FilmRoll> getFilmRollLiveData() {
        return filmRollLiveData;
    }

    public LiveData<DevelopmentInfo> getDevelopmentInfoLiveData() {
        return developmentInfoLiveData;
    }
}
