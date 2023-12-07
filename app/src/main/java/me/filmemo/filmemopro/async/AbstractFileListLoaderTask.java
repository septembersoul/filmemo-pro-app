package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 01.12.2023.
 */

import androidx.documentfile.provider.DocumentFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.StorageManager;

public abstract class AbstractFileListLoaderTask implements Callable<List<DocumentFile>> {

    private final StorageManager storageManager;

    public AbstractFileListLoaderTask(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    @Override
    public List<DocumentFile> call() throws Exception {
        List<DocumentFile> fillInList = new ArrayList<>();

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
        return fillInList;
    }

    /**
     * Checks if file should be added to the list.
     *
     * @param file File to be checked
     * @return TRUE if file matches conditions; FALSE otherwise
     */
    protected abstract boolean testFile(DocumentFile file);

    protected abstract DocumentFile sourceDir() throws StorageException;

    protected StorageManager getStorageManager() {
        return storageManager;
    }
}
