package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 01.12.2023.
 */

import androidx.documentfile.provider.DocumentFile;

import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.StorageManager;

public class ExportFileListLoaderTask extends AbstractFileListLoaderTask {

    public ExportFileListLoaderTask(StorageManager storageManager) {
        super(storageManager);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean testFile(DocumentFile file) {
        if(file != null && file.getName() != null) {
            return file.isFile()
                    && file.getName().endsWith(".pdf");
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected DocumentFile sourceDir() throws StorageException {
        return getStorageManager().getExportDir();
    }

}
