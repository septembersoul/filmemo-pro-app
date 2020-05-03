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

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.DevelopmentInfoCUDTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelopmentEditViewModel extends AndroidViewModel {


    private final DB database;
    private final LiveData<List<Chemistry>> developerList;
    private final LiveData<List<Chemistry>> fixerList;
    private final LiveData<List<Chemistry>> stopBathList;

    private MediatorLiveData<DevelopmentInfo> liveDevelopmentInfo;

    private List<String> dilutionList;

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

    public void init(final String filmId, final String defaultIso, List<String> dilutionList) {
        this.dilutionList = dilutionList;
        if(liveDevelopmentInfo == null) {
            liveDevelopmentInfo = new MediatorLiveData<>();
            liveDevelopmentInfo.addSource(database.developmentInfoDao().forFilm(filmId), (data) -> {
                if (data == null) {
                    data = new DevelopmentInfo();
                    data.setFilmId(filmId);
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

    public int getDeveloperSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(developerList.getValue());
        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getDeveloper()) ) {
            int index = titles.indexOf(info.getDeveloper());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setDeveloperSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(developerList.getValue());
        String selected = titles.get(index);
        if(info != null) {
            if (info.getDeveloper().equals(selected)) {
                return;
            }
            info.setDeveloper(selected);
        }
    }

    public int getDilutionSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null && !dilutionList.isEmpty() && !StringUtil.isBlank(info.getDilution()) ) {
            int index = dilutionList.indexOf(info.getDilution());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setDilutionSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        String selected = dilutionList.get(index);
        if(info != null) {
            if (info.getDilution().equals(selected)) {
                return;
            }
            info.setDilution(selected);
        }
    }

    public int getFixerSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(fixerList.getValue());
        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getFixer()) ) {
            int index = titles.indexOf(info.getFixer());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setFixerSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(fixerList.getValue());
        String selected = titles.get(index);
        if(info != null) {
            if (info.getFixer().equals(selected)) {
                return;
            }
            info.setFixer(selected);
        }
    }

    public int getStopBathSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(stopBathList.getValue());
        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getStopBath()) ) {
            int index = titles.indexOf(info.getStopBath());
            return index > -1 ? index : 0;
        }
        return 0;
    }

    public void setStopBathSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        List<String> titles = DataUtil.collectTitles(stopBathList.getValue());
        String selected = titles.get(index);
        if(info != null) {
            if (info.getStopBath().equals(selected)) {
                return;
            }
            info.setStopBath(selected);
        }
    }

    public void save() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null) {
            if (StringUtil.isBlank(info.getId())) {
                add(info);
            } else {
                update(info);
            }
        }
    }

    private void add(DevelopmentInfo object) {
        object.setId(PrimaryKeyGenerator.nextKey());
        new DevelopmentInfoCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(object);
    }

    private void update(DevelopmentInfo object) {
        new DevelopmentInfoCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(object);
    }
}
