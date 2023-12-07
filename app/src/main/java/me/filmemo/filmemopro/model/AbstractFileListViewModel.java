package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.app.Application;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.AbstractFileListLoaderTask;
import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.exception.StorageException;

public abstract class AbstractFileListViewModel extends BaseViewModel {

    private final MutableLiveData<List<DocumentFile>> fileList;

    public AbstractFileListViewModel(@NonNull Application application) {
        super(application);
        this.fileList = new MutableLiveData<>(new ArrayList<>());
    }

    public LiveData<List<DocumentFile>> getFileList() {
        return fileList;
    }

    public void reloadFiles() {
        getTaskRunner().executeAsync(
                createFileListLoader(),
                new TaskRunner.TaskListener<>() {
                    @Override
                    public void onTaskPreExecute() {
                        //
                    }

                    @Override
                    public void onTaskComplete(List<DocumentFile> result) {
                        fileList.postValue(result);
                    }

                    @Override
                    public void onTaskError(Throwable exception) {
                        if (exception instanceof StorageException) {
                            Toast.makeText(getApplication(), R.string.error_storage_dir_undefined, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(getApplication(), getApplication().getResources()
                                            .getString(R.string.dlg_failed_load_file_list), Toast.LENGTH_SHORT)
                                    .show();
                        }
                        exception.printStackTrace();
                    }
                }
        );
    }

    /**
     * Removes file from the list.
     *
     * @param file File to be removed
     */
    public void removeFile(DocumentFile file) {
        List<DocumentFile> val = fileList.getValue();
        if (val != null && val.contains(file)) {
            val.remove(file);
            fileList.postValue(val);
        }
    }

    public void flushFileList() {
        this.fileList.postValue(new ArrayList<>());
    }

    protected abstract AbstractFileListLoaderTask createFileListLoader();

}
