package me.filmemo.filmemopro.service;

import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.JobIntentService;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.io.File;
import java.io.FileNotFoundException;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.ReadOnlyStorageException;
import me.filmemo.filmemopro.activities.MainActivity;
import me.filmemo.filmemopro.util.StorageUtil;
import me.filmemo.filmemopro.util.StringUtil;

abstract public class AbstractBackupService extends JobIntentService {

    public static final String EXTRA_BACKUP_STATUS = "me.filmemo.filmemopro.service.BACKUP_STATUS";
    public static final String EXTRA_BACKUP_STATUS_MESS = "me.filmemo.filmemopro.service.BACKUP_STATUS_MESSAGE";
    public static final String EXTRA_BACKUP_FILE_PATH = "me.filmemo.filmemopro.service.BACKUP_FILE_PATH";

    private static final String TAG = "AbstractBackupService";

    protected interface JsonProperties {
        String FILMS = "films";
        String CAMERAS = "cameras";
        String LENSES = "lenses";
        String FILTERS = "filters";
        String CHEMISTRY = "chemistry";
        String DEV_INFO = "development";
    }

    protected abstract String getBroadcastAction();

    protected abstract String getSuccessNotificationTitle();

    protected abstract String getFailedNotificationTitle();

    protected abstract void doWork(@NonNull Intent workIntent) throws Exception;

    @Override
    protected void onHandleWork(@NonNull Intent workIntent) {
        boolean failed = false;
        String message = "";
        try {
            if (!StorageUtil.isExternalStorageWritable()) {
                throw new ReadOnlyStorageException();
            } else {
                doWork(workIntent);
            }
        } catch (FileNotFoundException ex) {
            Log.e(TAG,"Service failed", ex);
            failed = true;
            message = getResources().getString(R.string.error_file_not_found);
        } catch (ReadOnlyStorageException ex) {
            Log.e(TAG,"Service failed", ex);
            failed = true;
            message = getResources().getString(R.string.error_storage_not_writable);
        } catch (Exception ex) {
            Log.e(TAG,"Service failed", ex);
            failed = true;
        }

        postStatus(failed, message);
        broadcastIntent(!failed, message);
    }

    /**
     * Removes existent temp directory with all content and creates new dir.
     *
     * @return New temp dir
     */
    protected File flushTmpDir() {
        File tmpDir = new File(StorageUtil.getBackupTempDirPath());
        if(tmpDir.exists()) {
            StorageUtil.deleteDirectory(tmpDir);
        }
        tmpDir.mkdirs();
        return tmpDir;
    }

    protected void broadcastIntent(boolean status, String message) {
        Intent localIntent = new Intent()
                .setAction(getBroadcastAction())
                .putExtra(EXTRA_BACKUP_STATUS, status)
                .putExtra(EXTRA_BACKUP_STATUS_MESS, message);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(localIntent);
    }

    /**
     * Posts status to notification bar.
     *
     * @param failed TRUE if process failed
     * @param message Additional message text
     */
    protected void postStatus(boolean failed, String message) {
        String title = failed ? getFailedNotificationTitle() : getSuccessNotificationTitle();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            message = !StringUtil.isBlank(message) ? title + ". " + message : title;
            title = getResources().getString(R.string.app_name);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, MainActivity.STATUS_CHANNEL)
                .setSmallIcon(R.drawable.ic_filmemo_notif)
                .setContentTitle(title)
                .setContentText(message)
//                .setContentText("Much longer text that cannot fit one line...")
//                .setStyle(new NotificationCompat.BigTextStyle()
//                        .bigText("Much longer text that cannot fit one line..."))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(601, builder.build());
    }

}
