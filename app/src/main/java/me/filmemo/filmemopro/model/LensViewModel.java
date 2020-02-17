package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * View model for "View Lens" activity.
 *
 * @author Taras Kortunov 2019-05-05
 * @see me.filmemo.filmemopro.activities.LensViewActivity
 */
public class LensViewModel extends AndroidViewModel {

    private LiveData<Lens> liveLens;
    private final MutableLiveData<Boolean> firstFocalVisible = new MutableLiveData<>();
    private final MutableLiveData<Boolean> secondFocalVisible = new MutableLiveData<>();
    private final DB database;

    public LensViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String lensId) {
        if(!StringUtil.isBlank(lensId)) {
            liveLens = database.lensDao().loadById(lensId);
        }
    }

//    public void setLens(Lens lens) {
//        liveLens.setValue(lens);
//        firstFocalVisible.setValue(
//                !StringUtil.isBlank(lens.getFocus1())
//        );
//        secondFocalVisible.setValue(
//                !StringUtil.isBlank(lens.getFocus2())
//        );
//    }

    public LiveData<Lens> getLiveLens() {
        return liveLens;
    }

    public MutableLiveData<Boolean> getFirstFocalVisible() {
        return firstFocalVisible;
    }

    public MutableLiveData<Boolean> getSecondFocalVisible() {
        return secondFocalVisible;
    }

    public void setFocalVisible(int groupNumber, boolean visible) {
        if(groupNumber == 1) {
            firstFocalVisible.setValue(visible);
        } else {
            secondFocalVisible.setValue(visible);
        }
    }

}
