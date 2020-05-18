package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 03.05.2020.
 */

import android.app.Application;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.DevelopmentInfoCUDTask;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelopmentInfoViewModel extends AndroidViewModel {

    private final DB database;
    private LiveData<FilmRoll> filmRollLiveData;
    private LiveData<DevelopmentInfo> developmentInfoLiveData;
    private LiveData<String> fixTime;
    private LiveData<String> agitationScheme;
    private LiveData<String> developer;
    private LiveData<String> fixer;
    private LiveData<String> stopBath;

    public DevelopmentInfoViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String filmId) {
        //todo Fahrenheit symbol ---->  \u2103

        if(filmRollLiveData == null) {
            filmRollLiveData = database.filmRollDao().loadById(filmId);
            developmentInfoLiveData = database.developmentInfoDao().forFilm(filmId);

            transformFixTime();
            transformAgitation();

            developer = Transformations.map(developmentInfoLiveData, develInfo -> {
                if(develInfo != null && !StringUtil.isBlank(develInfo.getDeveloper())) {
                     return develInfo.getDeveloper();
                }
                return getApplication().getResources().getString(R.string.default_developer);
            });
            fixer = Transformations.map(developmentInfoLiveData, develInfo -> {
                if(develInfo != null && !StringUtil.isBlank(develInfo.getFixer())) {
                    return develInfo.getFixer();
                }
                return getApplication().getResources().getString(R.string.default_fixer);
            });
            stopBath = Transformations.map(developmentInfoLiveData, develInfo -> {
                if(develInfo != null && !StringUtil.isBlank(develInfo.getStopBath())) {
                    return develInfo.getStopBath();
                }
                return getApplication().getResources().getString(R.string.default_stop_bath);
            });
        }
    }

    public LiveData<FilmRoll> getFilmRollLiveData() {
        return filmRollLiveData;
    }

    public LiveData<DevelopmentInfo> getDevelopmentInfoLiveData() {
        return developmentInfoLiveData;
    }

    public LiveData<String> getFixTime() {
        return fixTime;
    }

    public LiveData<String> getAgitationScheme() {
        return agitationScheme;
    }

    public LiveData<String> getDeveloper() {
        return developer;
    }

    public LiveData<String> getFixer() {
        return fixer;
    }

    public LiveData<String> getStopBath() {
        return stopBath;
    }

    public void delete(DevelopmentInfo entry) {
        new DevelopmentInfoCUDTask(database, AbstractCUDAsyncTask.Action.DELETE).execute(entry);
    }

    /////////////////////////////////////////////

    private void transformFixTime() {
        fixTime = Transformations.map(developmentInfoLiveData, develInfo -> {
            List<String> vals = new ArrayList<>();
            if(develInfo != null) {
                if (!StringUtil.isBlank(develInfo.getFixTimeA())) {
                    vals.add(develInfo.getFixTimeA());
                }
                if (!StringUtil.isBlank(develInfo.getFixTimeB())) {
                    vals.add(develInfo.getFixTimeB());
                }
            }
            return TextUtils.join(" + ", vals);
        });
    }

    private void transformAgitation() {
        agitationScheme = Transformations.map(developmentInfoLiveData, develInfo -> {
            List<String> vals = new ArrayList<>();
            if(develInfo != null) {
                if (!StringUtil.isBlank(develInfo.getAgitationStart())) {
                    vals.add(develInfo.getAgitationStart());
                }
                if (!StringUtil.isBlank(develInfo.getAgitationFurther())) {
                    vals.add(develInfo.getAgitationFurther());
                }
                if (!StringUtil.isBlank(develInfo.getAgitationRepeat())) {
                    vals.add(develInfo.getAgitationRepeat());
                }
            }
            return TextUtils.join(" / ", vals);
        });
    }
}
