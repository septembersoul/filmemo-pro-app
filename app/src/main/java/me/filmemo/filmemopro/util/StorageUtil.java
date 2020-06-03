package me.filmemo.filmemopro.util;

import android.os.Environment;

import java.io.File;

import me.filmemo.filmemopro.Constants;

public class StorageUtil {

    public static final String APP_ROOT_DIR = "FilmemoPro";
    public static final String APP_BACKUP_DIR = APP_ROOT_DIR + "/backup";
    public static final String APP_EXPORT_DIR = APP_ROOT_DIR + "/export";
    public static final String APP_BACKUP_TMP_DIR = APP_BACKUP_DIR + "/tmp";

    public static final String FILE_NAME_DATE_PATTERN = "yyyyMMdd_HHmmss";

    public static boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    public static boolean isExternalStorageReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state) ||
                Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

    public static boolean deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directoryToBeDeleted.delete();
    }

    public static String getExportDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_EXPORT_DIR;
    }

    public static String getBackupDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_BACKUP_DIR;
    }

    public static String getBackupTempDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_BACKUP_TMP_DIR;
    }

    public static String userFriendlyFileSize(long bytes) {
//        int unit = si ? 1000 : 1024;
        int unit = 1024;
        if (bytes < unit) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(unit));
//        String pre = (si ? "kMGTPE" : "KMGTPE").charAt(exp-1) + (si ? "" : "i");
        String pre = "KMGTPE".charAt(exp-1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(unit, exp), pre);
    }

    public static String parseDateStringFromBackupName(String fileName) {
        return fileName.replace(Constants.BACKUP_NAME_PREFIX, "").replace(".zip", "");
    }

    public static void createAppDirs() {
        boolean externalStorageReadable = StorageUtil.isExternalStorageReadable();
        boolean externalStorageWritable = StorageUtil.isExternalStorageWritable();
        File rootDir = new File(Environment.getExternalStorageDirectory().toString() + "/" + APP_ROOT_DIR);
        boolean res1 = rootDir.mkdirs();
        File bpDir = new File(getBackupDirPath());
        boolean res2 = bpDir.mkdirs();
    }

}
