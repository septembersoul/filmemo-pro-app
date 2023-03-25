package me.filmemo.filmemopro.async;

import android.content.Context;

import androidx.documentfile.provider.DocumentFile;

import me.filmemo.filmemopro.Constants;
import me.filmemo.filmemopro.exception.StorageException;

public class BackupFileListLoader extends AbstractFileListLoader {

    public BackupFileListLoader(Context context) {
        super(context);
    }

    @Override
    protected boolean testFile(DocumentFile file) {
        if(file != null && file.getName() != null) {
            return file.isFile()
                    && file.getName().startsWith(Constants.BACKUP_NAME_PREFIX)
                    && file.getName().endsWith(".zip");
        }
        return false;
    }

    @Override
    protected DocumentFile sourceDir() throws StorageException {
        return getStorageManager().getBackupDir();
    }

}
