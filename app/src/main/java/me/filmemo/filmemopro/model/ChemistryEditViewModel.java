package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2020-02-19.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.ChemistryCUDTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * View model for chemistry items.
 */
public class ChemistryEditViewModel extends AndroidViewModel {

    private final DB database;
    private LiveData<Chemistry> chemistry;

    public ChemistryEditViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
    }

    public void init(String entryId) {
        if(chemistry == null) {
            if(StringUtil.isBlank(entryId)) {
                chemistry = new MutableLiveData<>();
                Chemistry val = new Chemistry();
                ((MutableLiveData) chemistry).setValue(val);
            } else {
                chemistry = database.chemistryDao().loadById(entryId);
            }
        }
    }

    public LiveData<Chemistry> getChemistry() {
        return chemistry;
    }

    public void save() {
        Chemistry value = chemistry.getValue();
        if(value != null) {
            if (StringUtil.isBlank(value.getId())) {
                value.setId(PrimaryKeyGenerator.nextKey());
                new ChemistryCUDTask(database, AbstractCUDAsyncTask.Action.CREATE).execute(value);
            } else {
                new ChemistryCUDTask(database, AbstractCUDAsyncTask.Action.UPDATE).execute(value);
            }
        }
    }
}
