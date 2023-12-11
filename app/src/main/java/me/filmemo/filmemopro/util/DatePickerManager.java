package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 10.12.2023.
 */

import android.content.res.Resources;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Calendar;

import me.filmemo.filmemopro.R;

public class DatePickerManager {

    private final Resources resources;
    private final DatePickerDialog.OnDateSetListener onDateSetListener;
    private final TimePickerDialog.OnTimeSetListener onTimeSetListener;

    public DatePickerManager(Resources resources, DatePickerDialog.OnDateSetListener onDateSetListener,
                             TimePickerDialog.OnTimeSetListener onTimeSetListener) {
        this.resources = resources;
        this.onDateSetListener = onDateSetListener;
        this.onTimeSetListener = onTimeSetListener;
    }

    public DatePickerDialog createDatePicker(Calendar defaultDate) {
        DatePickerDialog picker = DatePickerDialog.newInstance(
                onDateSetListener,
                defaultDate.get(Calendar.YEAR),
                defaultDate.get(Calendar.MONTH),
                defaultDate.get(Calendar.DAY_OF_MONTH)
        );
        picker.setAccentColor(resources.getColor(R.color.colorPrimaryDark));
        return picker;
    }

    public TimePickerDialog createTimePicker(Calendar defaultDate) {
        TimePickerDialog picker = TimePickerDialog.newInstance(
                onTimeSetListener,
                defaultDate.get(Calendar.HOUR_OF_DAY),
                defaultDate.get(Calendar.MINUTE),
                true
        );
        picker.setAccentColor(resources.getColor(R.color.colorPrimaryDark));
        return picker;
    }

}
