package me.filmemo.filmemopro.util;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * @author Taras Kortunov 2019-05-01
 */
public class DateUtil {

    public static final String FORMAT_DATE_DEFAULT = "yyyy-MM-dd";

    public static final String FORMAT_TIME_DEFAULT = "HH:mm";

    public static final String FORMAT_DATE_TIME_DEFAULT = FORMAT_DATE_DEFAULT + " " + FORMAT_TIME_DEFAULT;

    public static String formatDate(long time, String format, String timeZoneId) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
//        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        dateFormat.setTimeZone(TimeZone.getTimeZone(timeZoneId));
        return dateFormat.format(time);
    }

    public static Date parseDate(String date, String format, String timeZoneId) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        dateFormat.setTimeZone(TimeZone.getTimeZone(timeZoneId));
        return dateFormat.parse(date);
    }

    public static Calendar calendarFromTimeMillis(long time) {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(time);
        return date;
    }

}
