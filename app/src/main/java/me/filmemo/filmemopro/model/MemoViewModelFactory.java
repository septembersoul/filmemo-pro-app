package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/**
 * View model factory placeholder. Just in case )))
 */
public class MemoViewModelFactory extends ViewModelProvider.NewInstanceFactory {

    private Application application;
    private Object[] params;

    public MemoViewModelFactory(Application application, Object... params) {
        this.application = application;
        this.params = params;
    }

    @Override
    @NonNull
    public <T extends ViewModel> T create(Class<T> modelClass) {
//        if (modelClass == BackupListViewModel.class) {
//            return (T) new BackupListViewModel(application, (List<File>) params[0]);
//        } else {
//            return super.create(modelClass);
//        }
        return super.create(modelClass);
    }
}
