package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import android.os.AsyncTask;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AbstractFileListLoader extends AsyncTask<Void, Integer, List<File>> {

    public AbstractFileListLoader() {}

    /**
     * Checks if file should be added to the list.
     *
     * @param file File to be checked
     * @return TRUE if file matches conditions; FALSE otherwise
     */
    protected abstract boolean testFile(File file);

    protected abstract String sourceDirPath();

    @Override
    protected List<File> doInBackground(Void... voids) {
        List<File> fillInList = new ArrayList<>();
        File dir = new File(sourceDirPath());
        if(dir.exists()) {
            File[] allContents = dir.listFiles();
            if (allContents != null) {
                for (File file : allContents) {
                    if(testFile(file)) {
                        fillInList.add(file);
                    }
                }
            }
        }
        Collections.sort(fillInList, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        return fillInList;
    }
}
