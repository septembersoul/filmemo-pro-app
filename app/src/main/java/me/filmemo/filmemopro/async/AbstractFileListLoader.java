package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.widget.Toast;

import androidx.documentfile.provider.DocumentFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.StorageManager;

public abstract class AbstractFileListLoader extends AsyncTask<Void, Integer, List<DocumentFile>> {

    private final Context context;

    private final StorageManager storageManager;

    public AbstractFileListLoader(Context context) {
        this.context = context;
        storageManager = new StorageManager(context);
    }

    protected StorageManager getStorageManager() {
        return storageManager;
    }

    /**
     * Checks if file should be added to the list.
     *
     * @param file File to be checked
     * @return TRUE if file matches conditions; FALSE otherwise
     */
    protected abstract boolean testFile(DocumentFile file);

    protected abstract DocumentFile sourceDir() throws StorageException;

    @Override
    protected List<DocumentFile> doInBackground(Void... voids) {
        List<DocumentFile> fillInList = new ArrayList<>();
        try {
            DocumentFile dir = sourceDir();
            if (dir.exists()) {
                DocumentFile[] allContents = dir.listFiles();
                for (DocumentFile file : allContents) {
                    if (testFile(file)) {
                        fillInList.add(file);
                    }
                }
            }
            Collections.sort(fillInList, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        } catch (StorageException ex) {
            Handler handler =  new Handler(context.getMainLooper());
            handler.post(() -> Toast.makeText(context, R.string.error_storage_dir_undefined,Toast.LENGTH_LONG).show());
        }
        return fillInList;
    }
}
