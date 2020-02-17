package me.filmemo.filmemopro.async;

import android.os.AsyncTask;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.filmemo.filmemopro.Constants;
import me.filmemo.filmemopro.util.StorageUtil;

public class BackupFileListLoader extends AsyncTask<Void, Integer, List<File>> {


    public BackupFileListLoader() {
    }

    @Override
    protected List<File> doInBackground(Void... voids) {
        List<File> fillInList = new ArrayList<>();
        File dir = new File(StorageUtil.getBackupDirPath());
        if(dir.exists()) {
            File[] allContents = dir.listFiles();
            if (allContents != null) {
                for (File file : allContents) {
                    if(file.isFile()
                            && file.getName().startsWith(Constants.BACKUP_NAME_PREFIX)
                            && file.getName().endsWith(".zip"))
                    {
                        fillInList.add(file);
                    }
                }
            }
        }
        Collections.sort(fillInList, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        return fillInList;
    }
}
