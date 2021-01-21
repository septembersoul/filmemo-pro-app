package me.filmemo.filmemopro.activities.fragments;

import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Calendar;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.DateUtil;

public abstract class FragmentWithDatePicker extends Fragment
        implements DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener
{

    protected DatePickerDialog createDatePicker(Calendar defaultDate) {
        DatePickerDialog picker = DatePickerDialog.newInstance(
                this,
                defaultDate.get(Calendar.YEAR),
                defaultDate.get(Calendar.MONTH),
                defaultDate.get(Calendar.DAY_OF_MONTH)
        );
        picker.setAccentColor(getResources().getColor(R.color.colorPrimaryDark));
        return picker;
    }

    protected TimePickerDialog createTimePicker(Calendar defaultDate) {
        TimePickerDialog picker = TimePickerDialog.newInstance(
                this,
                defaultDate.get(Calendar.HOUR_OF_DAY),
                defaultDate.get(Calendar.MINUTE),
                true
        );
        picker.setAccentColor(getResources().getColor(R.color.colorPrimaryDark));
        return picker;
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {

    }

    @Override
    public void onTimeSet(TimePickerDialog view, int hourOfDay, int minute, int second) {

    }

    protected void updateDateTimeText(Calendar date, String timeZone) {
        getDateTextField().setText(
                DateUtil.formatDate(
                        date.getTimeInMillis(), DateUtil.FORMAT_DATE_TIME_DEFAULT, timeZone
                )
        );
    }

    protected abstract TextView getDateTextField();

}
