package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 17.03.2020.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.util.DataUtil;

public class ChemistryViewModel extends AndroidViewModel {

    private MutableLiveData<Chemistry> liveChemistry = new MutableLiveData<>();
    private MutableLiveData<String> typeString = new MutableLiveData<>();

    public ChemistryViewModel(@NonNull Application application) {
        super(application);
    }

    public void setChemistry(Chemistry chemistry) {
        liveChemistry.postValue(chemistry);
        typeString.postValue(DataUtil.chemistryTypeString(chemistry.getType(), getApplication().getResources()));
    }

    public MutableLiveData<Chemistry> getLiveChemistry() {
        return liveChemistry;
    }

    public MutableLiveData<String> getTypeString() {
        return typeString;
    }
}
