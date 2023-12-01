package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-12-10.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.text.ParseException;
import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.FilmRollTask;
import me.filmemo.filmemopro.db.QueryUtils;
import me.filmemo.filmemopro.vo.FilmFilterData;

/**
 * @author OneDX LLC
 */
public class FilmListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<FilmRoll>> currentLiveList;
    private final MediatorLiveData<List<FilmRoll>> list  = new MediatorLiveData<>();
    private final MutableLiveData<FilmFilterData> currentFilter = new MutableLiveData<>();

    public FilmListViewModel(@NonNull Application application) {
        super(application);
    }

    public void setCurrentFilter(FilmFilterData filter) throws ParseException {
        if(filter == null || filter.equals(currentFilter.getValue())) return;
        this.currentFilter.setValue(filter);
        loadFilteredList();
    }

    public MutableLiveData<FilmFilterData> getCurrentFilter() {
        return currentFilter;
    }

    public LiveData<List<FilmRoll>> getList() {
        return list;
    }

    protected void loadFilteredList() throws ParseException {
        list.removeSource(currentLiveList);
        currentLiveList = getDatabase().filmRollDao()
                .filteredList(QueryUtils.fromFilmFilter(currentFilter.getValue()));
        list.addSource(currentLiveList, list::setValue);
    }

    public void delete(FilmRoll object, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new FilmRollTask(getDatabase(), AbstractCudTask.Action.DELETE, new FilmRoll[]{object}),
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
