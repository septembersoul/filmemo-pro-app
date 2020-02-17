package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-05-16.
 */

import androidx.room.TypeConverter;

import java.util.Date;

/**
 * @author The New Medical Product Server LLC
 */
public class DateToStampConverter {

    @TypeConverter
    public static Date toDate(Long timestamp) {
        return timestamp == null ? null : new Date(timestamp);
    }

    @TypeConverter
    public static Long toTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

}
