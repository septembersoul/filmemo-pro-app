package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 11.02.2023.
 */

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;
import androidx.preference.PreferenceManager;

import java.util.Locale;

import me.filmemo.filmemopro.Constants;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.exception.NotWritableDirException;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.exception.UndefinedStorageDirException;

public class StorageManager {

    public static final String APP_BACKUP_DIR = "backup";
    public static final String APP_EXPORT_DIR = "export";
    public static final String APP_BACKUP_TMP_DIR = "tmp";

    public static final String FILE_NAME_DATE_PATTERN = "yyyyMMdd_HHmmss";

    private final Context context;
    private final SharedPreferences preferences;

    public StorageManager(Context context) {
        this.context = context;
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public void saveRootDir(Uri uri) {
        final int takeFlags = (Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        // Check for the freshest data.
        context.getContentResolver().takePersistableUriPermission(uri, takeFlags);

        preferences.edit().putString(context.getString(R.string.PREF_KEY_STORAGE_PATH), uri.toString())
                .apply();
    }

    public DocumentFile getExportDir() throws StorageException {
        Uri root = loadRootUri();
        DocumentFile dir = DocumentFile.fromTreeUri(context, root);
        if (dir != null) {
            return findOrCreateDirectory(dir, APP_EXPORT_DIR);
        }
        throw new StorageException("Cannot create export dir");
    }

    public DocumentFile getBackupDir() throws StorageException {
        Uri root = loadRootUri();
        DocumentFile dir = DocumentFile.fromTreeUri(context, root);
        if (dir != null) {
            return findOrCreateDirectory(dir, APP_BACKUP_DIR);
        }
        throw new StorageException("Cannot create backup dir");
    }

    public DocumentFile getBackupTempDir() throws StorageException {
        DocumentFile backupDir = getBackupDir();
        return findOrCreateDirectory(backupDir, APP_BACKUP_TMP_DIR);
    }

    public boolean deleteResource(DocumentFile resource) {
        if(resource.exists()) {
            if (resource.isDirectory()) {
                DocumentFile[] documentFiles = resource.listFiles();
                for (DocumentFile file : documentFiles) {
                    deleteResource(file);
                }
            }
            return resource.delete();
        }
        return true;
    }

    public static String userFriendlyFileSize(long bytes) {
//        int unit = si ? 1000 : 1024;
        int unit = 1024;
        if (bytes < unit) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(unit));
//        String pre = (si ? "kMGTPE" : "KMGTPE").charAt(exp-1) + (si ? "" : "i");
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format(Locale.getDefault(),"%.1f %sB", bytes / Math.pow(unit, exp), pre);
    }

    public static String parseDateStringFromBackupName(String fileName) {
        return fileName.replace(Constants.BACKUP_NAME_PREFIX, "").replace(".zip", "");
    }

    ///////////////////////////////////

    private Uri loadRootUri() throws UndefinedStorageDirException, NotWritableDirException {
        String val = preferences.getString(context.getString(R.string.PREF_KEY_STORAGE_PATH), "");
        if(!StringUtil.isBlank(val)) {
            Uri uri = Uri.parse(val);
            DocumentFile dir = DocumentFile.fromTreeUri(context, uri);
            if(dir != null) {
                if(!dir.exists())
                    throw new UndefinedStorageDirException();
                if(!dir.canWrite())
                    throw new NotWritableDirException();
                return uri;
            }
        }
        throw new UndefinedStorageDirException();
    }

    private DocumentFile findOrCreateDirectory(DocumentFile parent, String name) throws StorageException {
        DocumentFile subdir = parent.findFile(name);
        if (subdir == null)
            subdir = parent.createDirectory(name);
        if(subdir != null) return subdir;
        throw new StorageException("Failed to create subdirectory in " + parent.getUri().getPath());
    }

}
