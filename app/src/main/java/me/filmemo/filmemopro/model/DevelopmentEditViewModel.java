package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 18.04.2020.
 */

import android.app.Application;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import java.util.List;
import java.util.TimeZone;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.DevelopmentInfoTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.PreferencesConstants;
import me.filmemo.filmemopro.util.StringUtil;

public class DevelopmentEditViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Chemistry>> developerList;
    private LiveData<List<Chemistry>> fixerList;
    private LiveData<List<Chemistry>> stopBathList;

    private ArrayAdapter<CharSequence> developerAdapter;
    private ArrayAdapter<CharSequence> fixerAdapter;
    private ArrayAdapter<CharSequence> stopBathAdapter;

    private MediatorLiveData<DevelopmentInfo> liveDevelopmentInfo;

    //private List<String> dilutionList;

    public DevelopmentEditViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<DevelopmentInfo> getLiveDevelopmentInfo() {
        return liveDevelopmentInfo;
    }

    public void init(final String filmId, final String defaultIso,
                     SharedPreferences preferences) {

        developerList = getDatabase().chemistryDao().loadByType(Chemistry.TYPE_DEVELOPER);
        stopBathList = getDatabase().chemistryDao().loadByType(Chemistry.TYPE_STOP_BATH);
        fixerList = getDatabase().chemistryDao().loadByType(Chemistry.TYPE_FIXER);
        //this.dilutionList = dilutionList;
        Application app = getApplication();
        if(liveDevelopmentInfo == null) {
            liveDevelopmentInfo = new MediatorLiveData<>();
            liveDevelopmentInfo.addSource(getDatabase().developmentInfoDao().forFilm(filmId), (data) -> {
                if (data == null) {
                    String scale = preferences.getString(app.getString(R.string.PREF_KEY_TEMP_SCALE),
                            PreferencesConstants.TEMP_SCALE_CELSIUS);
                    data = new DevelopmentInfo();
                    data.setFilmId(filmId);
                    data.setDevelTemp(scale.equals(PreferencesConstants.TEMP_SCALE_CELSIUS) ? "20.0" : "68.0");
                    data.setDilution("stock");
                    data.setAgitationStart(preferences.getString(app.getString(R.string.PREF_KEY_AGITATION_START), "").trim());
                    data.setAgitationFurther(preferences.getString(app.getString(R.string.PREF_KEY_AGITATION_FURTHER), "").trim());
                    data.setAgitationRepeat(preferences.getString(app.getString(R.string.PREF_KEY_AGITATION_REPEAT), "").trim());
                    data.setFixTimeA(preferences.getString(app.getString(R.string.PREF_KEY_FIX_TIME), "").trim());
                    data.setFinalWashTime(preferences.getString(app.getString(R.string.PREF_KEY_WASH_TIME), "").trim());
                    data.setRinseAidTime(preferences.getString(app.getString(R.string.PREF_KEY_RINSE_TIME), "").trim());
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

    /**
     *
     * @return
     * @deprecated
     */
    public int getDeveloperSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null) {
            return DataUtil.getSelectedIndexFromAdapter(developerAdapter, info.getDeveloper());
        }
//        List<String> titles = DataUtil.collectTitles(developerList.getValue());
//        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getDeveloper()) ) {
//            int index = titles.indexOf(info.getDeveloper());
//            return index > -1 ? index : 0;
//        }
        return 0;
    }

    /**
     *
     * @return
     * @deprecated
     */
    public void setDeveloperSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        String selected  = DataUtil.getSelectedValueFromAdapter(developerAdapter, index);
//        List<String> titles = DataUtil.collectTitles(developerList.getValue());
//        String selected = titles.get(index);
        if(info != null) {
            if (info.getDeveloper().equals(selected)) {
                return;
            }
            info.setDeveloper(selected);
        }
    }

    /**
     *
     * @return
     * @deprecated
     */
    public int getDilutionSelection() {
//        DevelopmentInfo info = liveDevelopmentInfo.getValue();
//        if(info != null && !dilutionList.isEmpty() && !StringUtil.isBlank(info.getDilution()) ) {
//            int index = dilutionList.indexOf(info.getDilution());
//            return index > -1 ? index : 0;
//        }
        return 0;
    }

    /**
     *
     * @return
     * @deprecated
     */
    public void setDilutionSelection(int index) {
//        DevelopmentInfo info = liveDevelopmentInfo.getValue();
//        String selected = dilutionList.get(index);
//        if(info != null) {
//            if (info.getDilution().equals(selected)) {
//                return;
//            }
//            info.setDilution(selected);
//        }
    }

    /**
     *
     * @return
     * @deprecated
     */
    public int getFixerSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null) {
            return DataUtil.getSelectedIndexFromAdapter(fixerAdapter, info.getFixer());
        }
//        List<String> titles = DataUtil.collectTitles(fixerList.getValue());
//        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getFixer()) ) {
//            int index = titles.indexOf(info.getFixer());
//            return index > -1 ? index : 0;
//        }
        return 0;
    }

    /**
     *
     * @return
     * @deprecated
     */
    public void setFixerSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        String selected  = DataUtil.getSelectedValueFromAdapter(fixerAdapter, index);
//        List<String> titles = DataUtil.collectTitles(fixerList.getValue());
//        String selected = titles.get(index);
        if(info != null) {
            if (info.getFixer().equals(selected)) {
                return;
            }
            info.setFixer(selected);
        }
    }

    /**
     *
     * @return
     * @deprecated
     */
    public int getStopBathSelection() {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null) {
            return DataUtil.getSelectedIndexFromAdapter(stopBathAdapter, info.getStopBath());
        }
//        List<String> titles = DataUtil.collectTitles(stopBathList.getValue());
//        if(info != null && !titles.isEmpty() && !StringUtil.isBlank(info.getStopBath()) ) {
//            int index = titles.indexOf(info.getStopBath());
//            return index > -1 ? index : 0;
//        }
        return 0;
    }

    /**
     *
     * @return
     * @deprecated
     */
    public void setStopBathSelection(int index) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        String selected  = DataUtil.getSelectedValueFromAdapter(stopBathAdapter, index);
//        List<String> titles = DataUtil.collectTitles(stopBathList.getValue());
//        String selected = titles.get(index);
        if(info != null) {
            if (info.getStopBath().equals(selected)) {
                return;
            }
            info.setStopBath(selected);
        }
    }

    public void save(TaskRunner.TaskListener<Void> listener) {
        DevelopmentInfo info = liveDevelopmentInfo.getValue();
        if(info != null) {
            if (StringUtil.isBlank(info.getId())) {
                insert(info, listener);
            } else {
                update(info, listener);
            }
        }
    }

    public ArrayAdapter<CharSequence> getDeveloperAdapter() {
        return developerAdapter;
    }

    public void setDeveloperAdapter(ArrayAdapter<CharSequence> developerAdapter) {
        this.developerAdapter = developerAdapter;
    }

    public ArrayAdapter<CharSequence> getFixerAdapter() {
        return fixerAdapter;
    }

    public void setFixerAdapter(ArrayAdapter<CharSequence> fixerAdapter) {
        this.fixerAdapter = fixerAdapter;
    }

    public ArrayAdapter<CharSequence> getStopBathAdapter() {
        return stopBathAdapter;
    }

    public void setStopBathAdapter(ArrayAdapter<CharSequence> stopBathAdapter) {
        this.stopBathAdapter = stopBathAdapter;
    }

    //////////////////////////////////////////

    private void insert(DevelopmentInfo object, TaskRunner.TaskListener<Void> listener) {
        object.setId(PrimaryKeyGenerator.nextKey());
        getTaskRunner().executeAsync(
                new DevelopmentInfoTask(getDatabase(), AbstractCudTask.Action.CREATE, new DevelopmentInfo[]{object}),
                listener
        );
    }

    private void update(DevelopmentInfo object, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new DevelopmentInfoTask(getDatabase(), AbstractCudTask.Action.UPDATE, new DevelopmentInfo[]{object}),
                listener
        );
    }
}
