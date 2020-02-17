package me.filmemo.filmemopro.model;

import android.app.Application;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.BackupFileListLoader;

public class BackupListViewModel extends AndroidViewModel {

    private MutableLiveData<List<File>> fileList;

    public BackupListViewModel(@NonNull Application application) {
        super(application);
        this.fileList = new MutableLiveData<>(new ArrayList<>());
    }

    public LiveData<List<File>> getFileList() {
        return fileList;
    }

    public void reloadFiles() {
        try {
            fileList.postValue( new BackupFileListLoader().execute().get());
        } catch (Exception e) {
            Toast.makeText(getApplication(), getApplication().getResources()
                    .getString(R.string.dlg_failed_load_file_list), Toast.LENGTH_LONG)
                    .show();
            e.printStackTrace();
        }
    }

    /**
     * Removes file from the list.
     *
     * @param file File to be removed
     */
    public void removeFile(File file) {
        List<File> val = fileList.getValue();
        if(val != null && val.contains(file)) {
            val.remove(file);
            fileList.postValue(val);
        }
    }

    public void flushFileList() {
        this.fileList.postValue(new ArrayList<>());
    }

}
