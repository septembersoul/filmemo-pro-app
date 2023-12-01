package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 03.05.2020.
 */

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.DevelopmentInfoTask;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.PreferencesConstants;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelopmentInfoViewModel extends BaseViewModelWithDatabase {

    private LiveData<FilmRoll> filmRollLiveData;
    private LiveData<DevelopmentInfo> developmentInfoLiveData;
    private LiveData<String> fixTime;
    private LiveData<String> agitationScheme;
    private LiveData<String> developer;
    private LiveData<String> fixer;
    private LiveData<String> stopBath;
    private final MutableLiveData<String> scaleSymbol = new MutableLiveData<>();

    public DevelopmentInfoViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String filmId, SharedPreferences preferences) {
        String scale = preferences.getString(getApplication().getString(R.string.PREF_KEY_TEMP_SCALE),
                PreferencesConstants.TEMP_SCALE_CELSIUS);
        scaleSymbol.postValue(PreferencesConstants.TEMP_SCALE_CELSIUS.equals(scale) ? StringUtil.HTML_SYMBOL_CELSIUS : StringUtil.HTML_SYMBOL_FAHRENHEIT);

        if(filmRollLiveData == null) {
            filmRollLiveData = getDatabase().filmRollDao().loadById(filmId);
            developmentInfoLiveData = getDatabase().developmentInfoDao().forFilm(filmId);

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

    public void delete(DevelopmentInfo entry, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new DevelopmentInfoTask(getDatabase(), AbstractCudTask.Action.DELETE, new DevelopmentInfo[]{entry}),
                listener
        );
    }

    public MutableLiveData<String> getScaleSymbol() {
        return scaleSymbol;
    }

    /////////////////////////////////////////////

    private void transformFixTime() {
        fixTime = Transformations.map(developmentInfoLiveData, DataUtil::fixingTimeString);
    }

    private void transformAgitation() {
        agitationScheme = Transformations.map(developmentInfoLiveData, DataUtil::agitationSchemeString);
    }
}
