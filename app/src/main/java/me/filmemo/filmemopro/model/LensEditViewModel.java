package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.db.LensTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-30
 */
public class LensEditViewModel extends BaseViewModelWithDatabase {

    private LiveData<Lens> lens;
//    private String lensId;

    public LensEditViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String lensId) {
        if(lens == null) {
            if (StringUtil.isBlank(lensId)) {
                lens = new MutableLiveData<>();
                Lens val = new Lens();
                ((MutableLiveData) lens).setValue(val);
            } else {
                lens = getDatabase().lensDao().loadById(lensId);
            }
        }
    }

    public LiveData<Lens> getLens() {
        return lens;
    }

    public void saveLens(TaskRunner.TaskListener<Void> listener) {
        Lens val = lens.getValue();
        if(val != null) {
            AbstractCudTask<Lens> task;
            if (StringUtil.isBlank(val.getId())) {
                val.setId(PrimaryKeyGenerator.nextKey());
                task = new LensTask(getDatabase(), AbstractCudTask.Action.CREATE, new Lens[]{val});
            } else {
                task = new LensTask(getDatabase(), AbstractCudTask.Action.UPDATE, new Lens[]{val});
            }
            getTaskRunner().executeAsync(task, listener);
        }
    }

}
