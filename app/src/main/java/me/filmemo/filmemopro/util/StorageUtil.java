package me.filmemo.filmemopro.util;

import android.os.Environment;

public class StorageUtil {

    public static final String APP_BACKUP_DIR = "/backup";
    public static final String APP_EXPORT_DIR = "/export";
    public static final String APP_BACKUP_TMP_DIR = APP_BACKUP_DIR + "/tmp";

    public static final String FILE_NAME_DATE_PATTERN = "yyyyMMdd_HHmmss";


    /**
     * @deprecated
     * @return
     */
    @Deprecated
    public static String getExportDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_EXPORT_DIR;
    }

    /**
     * @deprecated
     * @return
     */
    @Deprecated
    public static String getBackupDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_BACKUP_DIR;
    }

}
