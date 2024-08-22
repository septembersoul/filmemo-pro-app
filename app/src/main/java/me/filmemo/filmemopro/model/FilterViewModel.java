package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.FilterTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-29
 */
public class FilterViewModel extends BaseViewModelWithDatabase implements INameDescriptionModel {

    private LiveData<Filter> filter;

    public FilterViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String filterId) {
        if(filter == null) {
            if(StringUtil.isBlank(filterId)) {
                filter = new MutableLiveData<>();
                Filter val = new Filter();
                ((MutableLiveData) filter).setValue(val);
            } else {
                filter = getDatabase().filterDao().loadById(filterId);
            }
        }
    }

    public LiveData<Filter> getFilter() {
        return filter;
    }

    public void saveFilter(TaskRunner.TaskListener<Void> listener) {
        Filter val = filter.getValue();
        if(val != null) {
            AbstractCudTask.Action action;
            if (StringUtil.isBlank(val.getId())) {
                val.setId(PrimaryKeyGenerator.nextKey());
                action = AbstractCudTask.Action.CREATE;
            } else {
                action = AbstractCudTask.Action.UPDATE;
            }
            getTaskRunner().executeAsync(
                    new FilterTask(getDatabase(), action, new Filter[]{val}),
                    listener
            );
        }
    }

    @Override
    public String getName() {
        var filter = getFilter().getValue();
        if (filter != null) {
            return filter.getTitle();
        }
        return "";
    }

    @Override
    public void setName(String name) {
        var filter = getFilter().getValue();
        if (filter != null) {
            filter.setTitle(name);
        }
    }

    @Override
    public String getDescription() {
        var filter = getFilter().getValue();
        if (filter != null) {
            return filter.getDescription();
        }
        return "";
    }

    @Override
    public void setDescription(String description) {
        var filter = getFilter().getValue();
        if (filter != null) {
            filter.setDescription(description);
        }
    }
}
