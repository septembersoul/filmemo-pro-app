package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 18.04.2020.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import java.util.List;
import java.util.TimeZone;

import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;

public class DevelopmentEditViewModel extends AndroidViewModel {


    private final DB database;
    private final LiveData<List<Chemistry>> developerList;
    private final LiveData<List<Chemistry>> fixerList;
    private final LiveData<List<Chemistry>> stopBathList;

    private MediatorLiveData<DevelopmentInfo> liveDevelopmentInfo;

    public DevelopmentEditViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
        developerList = database.chemistryDao().loadByType(Chemistry.TYPE_DEVELOPER);
        fixerList = database.chemistryDao().loadByType(Chemistry.TYPE_FIXER);
        stopBathList = database.chemistryDao().loadByType(Chemistry.TYPE_STOP_BATH);
    }

    public LiveData<DevelopmentInfo> getLiveDevelopmentInfo() {
        return liveDevelopmentInfo;
    }

    public void init(String filmId, String defaultIso) {
        if(liveDevelopmentInfo == null) {
            liveDevelopmentInfo = new MediatorLiveData<>();
            liveDevelopmentInfo.addSource(database.developmentInfoDao().forFilm(filmId), (data) -> {
                if (data == null) {
                    data = new DevelopmentInfo();
                    data.setDevelTemp("20.0");
                    data.setAgitationStart("01:00");
                    data.setAgitationFurther("00:10");
                    data.setAgitationRepeat("01:00");
                    data.setFixTimeA("05:00");
                    data.setFinalWashTime("10:00");
                    data.setRinseAidTime("00:30");
                    data.setCreated(System.currentTimeMillis());
                    data.setTimeZoneId(TimeZone.getDefault().getID());
                    data.setIso(defaultIso);
                }
                liveDevelopmentInfo.postValue(data);
            });
        }
    }

    public LiveData<List<Chemistry>> getDeveloperList() {
        return developerList;
    }

    public LiveData<List<Chemistry>> getFixerList() {
        return fixerList;
    }

    public LiveData<List<Chemistry>> getStopBathList() {
        return stopBathList;
    }
}
