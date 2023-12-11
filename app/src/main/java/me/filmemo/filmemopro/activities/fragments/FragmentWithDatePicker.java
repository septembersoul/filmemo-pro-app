package me.filmemo.filmemopro.activities.fragments;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Calendar;

import me.filmemo.filmemopro.util.DatePickerManager;
import me.filmemo.filmemopro.util.DateUtil;

public abstract class FragmentWithDatePicker extends Fragment
        implements DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener
{

    private DatePickerManager datePickerManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datePickerManager = new DatePickerManager(getResources(), this, this);
    }

    protected DatePickerManager getDatePickerManager() {
        return datePickerManager;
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
