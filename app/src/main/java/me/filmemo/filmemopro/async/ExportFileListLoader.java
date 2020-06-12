package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 11.06.2020.
 */

import java.io.File;

import me.filmemo.filmemopro.util.StorageUtil;

public class ExportFileListLoader extends AbstractFileListLoader {

    @Override
    protected boolean testFile(File file) {
        return file.isFile()
                && file.getName().endsWith(".pdf");
    }

    @Override
    protected String sourceDirPath() {
        return StorageUtil.getExportDirPath();
    }
}
