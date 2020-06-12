package me.filmemo.filmemopro.async;

import java.io.File;

import me.filmemo.filmemopro.Constants;
import me.filmemo.filmemopro.util.StorageUtil;

public class BackupFileListLoader extends AbstractFileListLoader {


    public BackupFileListLoader() {
    }

    @Override
    protected boolean testFile(File file) {
        return file.isFile()
                && file.getName().startsWith(Constants.BACKUP_NAME_PREFIX)
                && file.getName().endsWith(".zip");
    }

    @Override
    protected String sourceDirPath() {
        return StorageUtil.getBackupDirPath();
    }

}
