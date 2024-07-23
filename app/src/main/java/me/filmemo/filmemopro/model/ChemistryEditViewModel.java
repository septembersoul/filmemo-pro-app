package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2020-02-19.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.ChemistryTask;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * View model for chemistry items.
 */
public class ChemistryEditViewModel extends BaseViewModelWithDatabase {

    private LiveData<Chemistry> chemistry;

//    /**
//     * List of translated string representations of chemistry types.
//     */
//    private List<String> typeValues;
//    /**
//     * List of chemistry type keys stored to DB.
//     */
//    private List<String> typeKeys;

    public ChemistryEditViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String entryId) {
        if(chemistry == null) {
            if(StringUtil.isBlank(entryId)) {
                chemistry = new MutableLiveData<>();
                Chemistry val = new Chemistry();
                ((MutableLiveData) chemistry).setValue(val);
            } else {
                chemistry = getDatabase().chemistryDao().loadById(entryId);
            }
        }
    }

//    public void setTypeKeys(List<String> typeKeys) {
//        this.typeKeys = typeKeys;
//    }

    public String getChemistryType() {
        Chemistry object = chemistry.getValue();
        if (object != null) {
            String s = DataUtil.chemistryTypeToTranslatedString(object.getType(), this.getApplication().getResources());
            return DataUtil.chemistryTypeToTranslatedString(object.getType(), this.getApplication().getResources());
        }
        return "";
    }

    public void setChemistryType(String type) {
        Chemistry object = chemistry.getValue();
        if (object != null) {
            object.setType(DataUtil.chemistryTranslatedStringToType(type, getApplication().getResources()));
        }
    }

//    /**
//     * @deprecated
//     * @return
//     */
//    public int getTypeSelection() {
//        Chemistry object = chemistry.getValue();
//        if(object != null && !StringUtil.isBlank(object.getType()) ) {
//            int index = typeKeys.indexOf(object.getType());
//            return index > -1 ? index : 0;
//        }
//        return 0;
//    }
//
//    /**
//     *
//     * @param index
//     * @deprecated
//     */
//    public void setTypeSelection(int index) {
//        Chemistry object = chemistry.getValue();
//        String selected = typeKeys.get(index);
//        if(object != null) {
//            if (object.getType().equals(selected)) {
//                return;
//            }
//            object.setType(selected);
//        }
//    }

    public LiveData<Chemistry> getChemistry() {
        return chemistry;
    }

    public void save(TaskRunner.TaskListener<Void> listener) {
        Chemistry value = chemistry.getValue();
        if(value != null) {
            AbstractCudTask.Action action = StringUtil.isBlank(value.getId())
                    ? AbstractCudTask.Action.CREATE : AbstractCudTask.Action.UPDATE;
            if (StringUtil.isBlank(value.getId())) {
                value.setId(PrimaryKeyGenerator.nextKey());
            }
            getTaskRunner().executeAsync(
                    new ChemistryTask(getDatabase(), action, new Chemistry[]{value}),
                    listener
            );
        }
    }
}
