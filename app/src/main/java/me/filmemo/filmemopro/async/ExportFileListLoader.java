package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.content.Context;

import androidx.documentfile.provider.DocumentFile;

import me.filmemo.filmemopro.exception.StorageException;

public class ExportFileListLoader extends AbstractFileListLoader {

    public ExportFileListLoader(Context context) {
        super(context);
    }

    @Override
    protected boolean testFile(DocumentFile file) {
        if(file != null && file.getName() != null) {
            return file.isFile()
                    && file.getName().endsWith(".pdf");
        }
        return false;
    }

    @Override
    protected DocumentFile sourceDir() throws StorageException {
        return getStorageManager().getExportDir();
    }
}
