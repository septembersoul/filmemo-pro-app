package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 30.05.2020.
 */

import android.os.Build;

import androidx.core.app.JobIntentService;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.MainActivity;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @deprecated
 */
public abstract class AbstractService extends JobIntentService {

    /**
     * Posts status to notification bar.
     *
     * @param title Notification title
     * @param message Additional message text
     * @param id Message ID
     */
    protected void postStatus(String title, String message, int id) {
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
        notificationManager.notify(id, builder.build());
    }

}
