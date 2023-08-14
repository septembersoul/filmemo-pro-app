package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 12.08.2023.
 */

import android.content.Context;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.work.Data;
import androidx.work.WorkerParameters;

import java.io.FileNotFoundException;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.ReadOnlyStorageException;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.StorageManager;

/**
 * <a href="https://developer.android.com/guide/background/persistent/getting-started/define-work">Docs</a>
 */
public abstract class AbstractBackupWorker extends BaseWorker {

    private final StorageManager storageManager;

    private final DB database;

    protected interface JsonProperties {
        String FILMS = "films";
        String CAMERAS = "cameras";
        String LENSES = "lenses";
        String FILTERS = "filters";
        String CHEMISTRY = "chemistry";
        String DEV_INFO = "development";
    }

    public AbstractBackupWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        storageManager = new StorageManager(getApplicationContext());
        database = DB.getDatabase(getApplicationContext());
    }

    @NonNull
    @Override
    public Result doWork() {
        String message = "";
        Resources resources = getApplicationContext().getResources();
        try {
            handleWork();
            postStatus(getSuccessMessage(), "", 600);
            return Result.success();
        } catch (FileNotFoundException ex) {
            message = resources.getString(R.string.error_file_not_found);
        } catch (ReadOnlyStorageException ex) {
            message = resources.getString(R.string.error_storage_not_writable);
        } catch (StorageException ex) {
            message = resources.getString(R.string.error_storage_dir_undefined);
        } catch (Exception ex) {
            message = getErrorMessage();
        }
        Data.Builder dataBuilder = new Data.Builder();
        dataBuilder.putString(DATA_ERROR_MESSAGE, message);
        String title = getErrorMessage();
        if(message.equals(title)) message = "";
        postStatus(title, message, 600);
        return Result.failure(dataBuilder.build());
    }

    protected abstract String getErrorMessage();

    protected abstract String getSuccessMessage();

    protected abstract void handleWork() throws Exception;

    protected StorageManager getStorageManager() {
        return storageManager;
    }

    protected DB getDatabase() {
        return database;
    }

    /**
     * Removes existent temp directory with all content and creates new dir.
     *
     * @return New temp dir path or NULL in case of failure.
     */
    protected DocumentFile flushTmpDir() throws StorageException {
        DocumentFile backupTempDir = storageManager.getBackupTempDir();
        if(backupTempDir.listFiles().length > 0) {
            storageManager.deleteResource(backupTempDir);
            return storageManager.getBackupTempDir();
        }
        return backupTempDir;
    }
}
