package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 13.08.2023.
 */

import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.MainActivity;
import me.filmemo.filmemopro.util.StringUtil;

public abstract class BaseWorker extends Worker {

    public static final String DATA_FILE_URI = "fileUri";
    public static final String  DATA_ERROR_MESSAGE = "error";

    public BaseWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    protected void postStatus(String title, String message, int id) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            message = !StringUtil.isBlank(message) ? title + ". " + message : title;
            title = getApplicationContext().getString(R.string.app_name);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), MainActivity.STATUS_CHANNEL)
                .setSmallIcon(R.drawable.ic_filmemo_notif)
                .setContentTitle(title)
                .setContentText(message)
//                .setContentText("Much longer text that cannot fit one line...")
//                .setStyle(new NotificationCompat.BigTextStyle()
//                        .bigText("Much longer text that cannot fit one line..."))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
        //TODO check POST_NOTIFICATIONS permission
        notificationManager.notify(id, builder.build());
    }

}
