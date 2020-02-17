package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.FilterCUDTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-29
 */
public class FilterViewModel extends AndroidViewModel {

    private LiveData<Filter> filter;
    private DB database;

    public FilterViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String filterId) {
        if(filter == null) {
            if(StringUtil.isBlank(filterId)) {
                filter = new MutableLiveData<>();
                Filter val = new Filter();
                ((MutableLiveData) filter).setValue(val);
            } else {
                filter = database.filterDao().loadById(filterId);
            }
        }
    }

    public LiveData<Filter> getFilter() {
        return filter;
    }

    public void saveFilter() {
        Filter val = filter.getValue();
        if(val != null) {
            if (StringUtil.isBlank(val.getId())) {
                val.setId(PrimaryKeyGenerator.nextKey());
                new FilterCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(val);
            } else {
                new FilterCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(val);
            }
        }
    }
}
