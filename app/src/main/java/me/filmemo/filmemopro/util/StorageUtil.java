package me.filmemo.filmemopro.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Environment;

import androidx.documentfile.provider.DocumentFile;
import androidx.preference.PreferenceManager;

import me.filmemo.filmemopro.R;

public class StorageUtil {

    public static final String APP_BACKUP_DIR = "/backup";
    public static final String APP_EXPORT_DIR = "/export";
    public static final String APP_BACKUP_TMP_DIR = APP_BACKUP_DIR + "/tmp";

    public static final String FILE_NAME_DATE_PATTERN = "yyyyMMdd_HHmmss";

    public static Optional<Uri> storageDirUri(Context context) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        String val = preferences.getString(context.getString(R.string.PREF_KEY_STORAGE_PATH), "");
        if(!StringUtil.isBlank(val)) {
            Uri uri = Uri.parse(val);
            DocumentFile dir = DocumentFile.fromTreeUri(context, uri);
            if(dir != null && dir.exists()) {
                return Optional.of(uri);
            }
        }
        return Optional.empty();
    }

//    public static void saveStorageDirUri(Context context, Uri uri) {
//        final int takeFlags = (Intent.FLAG_GRANT_READ_URI_PERMISSION
//                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//// Check for the freshest data.
//        context.getContentResolver().takePersistableUriPermission(uri, takeFlags);
//
//        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
//        preferences.edit().putString(context.getString(R.string.PREF_KEY_STORAGE_PATH), uri.getPath())
//                .apply();
//    }

    public static boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    public static boolean isExternalStorageReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state) ||
                Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

//    public static boolean deleteDirectory(File directoryToBeDeleted) {
//        File[] allContents = directoryToBeDeleted.listFiles();
//        if (allContents != null) {
//            for (File file : allContents) {
//                deleteDirectory(file);
//            }
//        }
//        return directoryToBeDeleted.delete();
//    }

    /**
     * @deprecated
     * @return
     */
    public static String getExportDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_EXPORT_DIR;
    }

    /**
     * @deprecated
     * @return
     */
    public static String getBackupDirPath() {
        return Environment.getExternalStorageDirectory().toString() + "/" + APP_BACKUP_DIR;
    }

//    /**
//     * @deprecated
//     * @return
//     */
//    public static String getBackupTempDirPath() {
//        return Environment.getExternalStorageDirectory().toString() + "/" + APP_BACKUP_TMP_DIR;
//    }

//    /**
//     *
//     * @param bytes
//     * @return
//     * @deprecated
//     */
//    public static String userFriendlyFileSize(long bytes) {
////        int unit = si ? 1000 : 1024;
//        int unit = 1024;
//        if (bytes < unit) return bytes + " B";
//        int exp = (int) (Math.log(bytes) / Math.log(unit));
////        String pre = (si ? "kMGTPE" : "KMGTPE").charAt(exp-1) + (si ? "" : "i");
//        String pre = "KMGTPE".charAt(exp-1) + "";
//        return String.format("%.1f %sB", bytes / Math.pow(unit, exp), pre);
//    }

//    /**
//     *
//     * @param fileName
//     * @return
//     * @deprecated
//     */
//    public static String parseDateStringFromBackupName(String fileName) {
//        return fileName.replace(Constants.BACKUP_NAME_PREFIX, "").replace(".zip", "");
//    }

//    public static void createAppDirs() {
//        boolean externalStorageReadable = StorageUtil.isExternalStorageReadable();
//        boolean externalStorageWritable = StorageUtil.isExternalStorageWritable();
//        File rootDir = new File(Environment.getExternalStorageDirectory().toString() + "/" + APP_ROOT_DIR);
//        boolean res1 = rootDir.mkdirs();
//        File bpDir = new File(getBackupDirPath());
//        boolean res2 = bpDir.mkdirs();
//    }

}
