package me.filmemo.filmemopro.model;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.databinding.BindingAdapter;

import me.filmemo.filmemopro.util.DateUtil;

public class BindingAdapters {

    public BindingAdapters() {
    }

    /**
     *
     * @param textView
     * @param timestamp
     * @param timeZoneId
     * @deprecated
     */
    @BindingAdapter({"timestamp", "timeZoneId"})
    public static void bindTimestamp(@NonNull TextView textView, long timestamp, String timeZoneId) {
        if(timeZoneId != null && timestamp > 0) {
            textView.setText(
                    DateUtil.formatDate(timestamp, DateUtil.FORMAT_DATE_TIME_DEFAULT, timeZoneId)
            );
        }
    }
}
