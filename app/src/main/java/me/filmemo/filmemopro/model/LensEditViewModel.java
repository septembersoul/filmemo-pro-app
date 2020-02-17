package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.db.LensCUDTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov 2019-05-30
 */
public class LensEditViewModel extends AndroidViewModel {

    private LiveData<Lens> lens;
//    private String lensId;
    private DB database;

    public LensEditViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String lensId) {
        if(lens == null) {
            if (StringUtil.isBlank(lensId)) {
                lens = new MutableLiveData<>();
                Lens val = new Lens();
                ((MutableLiveData) lens).setValue(val);
            } else {
                lens = database.lensDao().loadById(lensId);
            }
        }
    }

    public LiveData<Lens> getLens() {
        return lens;
    }

    public void saveLens() {
        Lens val = lens.getValue();
        if(val != null) {
            if (StringUtil.isBlank(val.getId())) {
                val.setId(PrimaryKeyGenerator.nextKey());
                new LensCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(val);
            } else {
                new LensCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(val);
            }
        }
    }

}
