package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 10.12.2023.
 */

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Calendar;

import me.filmemo.filmemopro.util.DatePickerManager;
import me.filmemo.filmemopro.util.DateUtil;

public abstract class BottomSheetDialogFragmentWithDatePicker extends BottomSheetDialogFragment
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
