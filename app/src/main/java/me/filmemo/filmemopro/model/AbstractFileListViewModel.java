package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.app.Application;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.AbstractFileListLoader;

public abstract class AbstractFileListViewModel extends AndroidViewModel {

    private MutableLiveData<List<DocumentFile>> fileList;

    public AbstractFileListViewModel(@NonNull Application application) {
        super(application);
        this.fileList = new MutableLiveData<>(new ArrayList<>());
    }

    public LiveData<List<DocumentFile>> getFileList() {
        return fileList;
    }

    public void reloadFiles() {
        try {
            fileList.postValue( createFileListLoader().execute().get());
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
    public void removeFile(DocumentFile file) {
        List<DocumentFile> val = fileList.getValue();
        if(val != null && val.contains(file)) {
            val.remove(file);
            fileList.postValue(val);
        }
    }

    public void flushFileList() {
        this.fileList.postValue(new ArrayList<>());
    }

    protected abstract AbstractFileListLoader createFileListLoader();

}
