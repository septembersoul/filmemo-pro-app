package me.filmemo.filmemopro.model;

import android.content.res.Resources;
import android.widget.TextView;

import androidx.databinding.InverseMethod;

import java.text.ParseException;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.StringUtil;

public class StdDateTimestampConverter {

    @InverseMethod("toTimestamp")
    public static String toString(TextView textView, long oldTimestamp, String timeZoneId, long value) {
        if(timeZoneId != null && value > 0) {
            return DateUtil.formatDate(value, DateUtil.FORMAT_DATE_TIME_DEFAULT, timeZoneId);
        }
        return textView.getText().toString();
    }

    public static long toTimestamp(TextView textView, long oldValue, String timeZoneId, String value) {
        if(!StringUtil.isBlank(value)) {
            try {
                long time = DateUtil.parseDate(value.trim(), DateUtil.FORMAT_DATE_TIME_DEFAULT, timeZoneId).getTime();
                textView.setError(null);
                return time;
            } catch (ParseException ex) {
                Resources resources = textView.getResources();
                String errStr = resources.getString(R.string.error_date_format);
                textView.setError(errStr);
            }
        }
        return oldValue;
    }

}
