package me.filmemo.filmemopro.activities.fragments.devel;
/*
 * Created by taraskortunov on 01.08.2024.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.DevelTemperatureDialogFragment;
import me.filmemo.filmemopro.activities.fragments.DevelTimePickerDialogFragment;
import me.filmemo.filmemopro.activities.fragments.FragmentWithDatePicker;
import me.filmemo.filmemopro.databinding.FragmentDevelFormBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;

/**
 * Form fragment with film development info
 */
public class DevelFormFragment extends FragmentWithDatePicker
        implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener,
        DevelTemperatureDialogFragment.TemperatureSelectedListener
{

    private DevelopmentEditViewModel viewModel;
    private FragmentDevelFormBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireParentFragment()).get(DevelopmentEditViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_devel_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));

        binding.timeButton.setOnClickListener(v -> {
            DevelTimePickerDialogFragment dialog =
                    DevelTimePickerDialogFragment.getInstance(binding.time.getEditText().getText().toString(), R.id.timeButton);
            dialog.setListener(this);
            dialog.show(getChildFragmentManager(), "develTimePicker");
        });
        binding.temperatureButton.setOnClickListener(v -> {
            DevelTemperatureDialogFragment dialog =
                    DevelTemperatureDialogFragment.getInstance(binding.temperature.getEditText().getText().toString());
            dialog.setListener(this);
            dialog.show(getChildFragmentManager(), "temperaturePicker");
        });
        binding.dateButton.setOnClickListener(viewObj -> openDatePicker());

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.getDeveloperList().observe(getViewLifecycleOwner(), list -> {
            ArrayAdapter<String> developerAdapter = new NoFilterArrayAdapter<>(
                    requireContext(),
                    R.layout.spinner_text_view,
                    DataUtil.collectTitles(list)
            );
            var typeList = (AutoCompleteTextView) binding.developerSelect.getEditText();
            if (typeList != null) {
                typeList.setAdapter(developerAdapter);
            }
        });


        ArrayAdapter<String> dilutionAdapter = new NoFilterArrayAdapter<>(
                requireContext(),
                R.layout.spinner_text_view,
                createDilutionList()
        );
        var typeList = (AutoCompleteTextView) binding.dilutionSelect.getEditText();
        if (typeList != null) {
            typeList.setAdapter(dilutionAdapter);
        }
    }

    @Override
    public void onTimeSelected(String time, int buttonId) {
        binding.time.getEditText().setText(time);
    }

    @Override
    public void onTemperatureSelected(String value) {
        binding.temperature.getEditText().setText(value);
    }

    private void openDatePicker() {
        if (getActivity() != null) {
            DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
            if (info != null) {
                Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
                DatePickerDialog dpd = getDatePickerManager().createDatePicker(date);
                dpd.show(getActivity().getSupportFragmentManager(), "DatePickerDialog");
            }
        }
    }

    private void openTimePicker() {
        if (getActivity() != null) {
            DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
            if (info != null) {
                Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
                TimePickerDialog dpd = getDatePickerManager().createTimePicker(date);
                dpd.show(getActivity().getSupportFragmentManager(), "TimePickerDialog");
            }
        }
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
        if(info!=null) {
            Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
            date.set(Calendar.YEAR, year);
            date.set(Calendar.MONTH, monthOfYear);
            date.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeText(date, info.getTimeZoneId());
            openTimePicker();
        }
    }

    @Override
    public void onTimeSet(TimePickerDialog view, int hourOfDay, int minute, int second) {
        DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
        if(info!=null) {
            Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
            date.set(Calendar.HOUR_OF_DAY, hourOfDay);
            date.set(Calendar.MINUTE, minute);
            date.set(Calendar.SECOND, second);
            updateDateTimeText(date, info.getTimeZoneId());
        }
    }

    @Override
    protected TextView getDateTextField() {
        return binding.dateInput;
    }

    private List<String> createDilutionList() {
        List<String> list = new ArrayList<>();
        list.add("stock");
        for (int i = 1; i <= 100; i++) {
            list.add("1+" + i);
        }
        return list;
    }
}
