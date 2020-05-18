package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 24.03.2020.
 */

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import me.filmemo.filmemopro.HasTitle;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.EditDevelopmentActivity;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.databinding.FragmentDevelopmentEditBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.DateUtil;

/**
 * Edit form for film development information.<br/>
 * Activities that contain this fragment must implement the
 * {@link DevelopmentEditFragment.OnFormSubmitListener} interface
 * to handle interaction events.
 */
public class DevelopmentEditFragment extends FragmentWithDatePicker
        implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener
{

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     * <p>
     * See the Android Training lesson <a href=
     * "http://developer.android.com/training/basics/fragments/communicating.html"
     * >Communicating with Other Fragments</a> for more information.
     */
    public interface OnFormSubmitListener {
        void onFormSubmit(DevelopmentInfo object);
    }

    private OnFormSubmitListener mListener;

    private DevelopmentEditViewModel viewModel;

    private String filmId;
    private String defaultIso;

    private Spinner developerSpinner;
    private Spinner fixerSpinner;
    private Spinner stopBathSpinner;

    private EditText dateText;
    private EditText develTimeText;
    private EditText temperatureText;

    private EditText stopBathTimeText;
    private EditText fixTimeAText;
    private EditText fixTimeBText;

    private EditText fixRemovalTimeText;
    private EditText washTimeText;
    private EditText rinseTimeText;

    private EditText agitationStartTimeText;
    private EditText agitationFurtherTimeText;
    private EditText agitationRepeatTimeText;

    public DevelopmentEditFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extractExtra();

        viewModel = new ViewModelProvider(this).get(DevelopmentEditViewModel.class);
        viewModel.init(filmId, defaultIso, createDilutionList());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        FragmentDevelopmentEditBinding binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_development_edit, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));
//        binding.setModel(viewModel);
        View view = binding.getRoot();

        developerSpinner = view.findViewById(R.id.spinnerDevel);
        fixerSpinner = view.findViewById(R.id.spinnerFixer);
        stopBathSpinner = view.findViewById(R.id.spinnerBath);
        Spinner dilutionSpinner = view.findViewById(R.id.spinnerDilution);

        dateText = view.findViewById(R.id.dateTimeText);
        develTimeText = view.findViewById(R.id.develTimeText);
        temperatureText = view.findViewById(R.id.temperatureText);

        stopBathTimeText = view.findViewById(R.id.stopTimeText);
        fixTimeAText = view.findViewById(R.id.fixTimeAText);
        fixTimeBText = view.findViewById(R.id.fixTimeBText);

        washTimeText = view.findViewById(R.id.washTimeText);
        fixRemovalTimeText = view.findViewById(R.id.fixRemovalTimeText);
        rinseTimeText = view.findViewById(R.id.rinseTimeText);

        agitationStartTimeText = view.findViewById(R.id.startTimeText);
        agitationFurtherTimeText = view.findViewById(R.id.furtherTimeText);
        agitationRepeatTimeText = view.findViewById(R.id.repeatTimeText);

        ArrayAdapter<String> dilutionAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, createDilutionList());
        dilutionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dilutionSpinner.setAdapter(dilutionAdapter);

        viewModel.getDeveloperList().observe(getViewLifecycleOwner(), list -> {
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                    getContext(),
//                    android.R.layout.simple_spinner_item,
//                    DataUtil.collectTitles(list)
//            );
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            developerSpinner.setAdapter(createSpinnerAdapter(list));
        });
        viewModel.getFixerList().observe(getViewLifecycleOwner(), list -> {
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                    getContext(),
//                    android.R.layout.simple_spinner_item,
//                    DataUtil.collectTitles(list)
//            );
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            fixerSpinner.setAdapter(createSpinnerAdapter(list));
        });
        viewModel.getStopBathList().observe(getViewLifecycleOwner(), list -> {
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                    getContext(),
//                    android.R.layout.simple_spinner_item,
//                    DataUtil.collectTitles(list)
//            );
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            stopBathSpinner.setAdapter(createSpinnerAdapter(list));
        });

        view.findViewById(R.id.develTimePickerButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(develTimeText.getText().toString(), R.id.develTimePickerButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });

        view.findViewById(R.id.temperaturePickerButton).setOnClickListener(v -> {
            DevelTemperatureDialogFragment newFragment =
                    DevelTemperatureDialogFragment.getInstance(temperatureText.getText().toString());
            newFragment.show(getChildFragmentManager(), "temperaturePicker");
        });

        view.findViewById(R.id.stopTimePickerButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(stopBathTimeText.getText().toString(), R.id.stopTimePickerButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.fixTimeAPickerButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(fixTimeAText.getText().toString(), R.id.fixTimeAPickerButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.fixTimeBPickerButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(fixTimeBText.getText().toString(), R.id.fixTimeBPickerButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });

        view.findViewById(R.id.washTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(washTimeText.getText().toString(), R.id.washTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.rinseTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(rinseTimeText.getText().toString(), R.id.rinseTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.fixRemovalTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(fixRemovalTimeText.getText().toString(), R.id.fixRemovalTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });

        view.findViewById(R.id.startTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(agitationStartTimeText.getText().toString(), R.id.startTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.furtherTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(agitationFurtherTimeText.getText().toString(), R.id.furtherTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });
        view.findViewById(R.id.repeatTimeButton).setOnClickListener(v -> {
            DevelTimePickerDialogFragment newFragment =
                    DevelTimePickerDialogFragment.getInstance(agitationRepeatTimeText.getText().toString(), R.id.repeatTimeButton);
            newFragment.show(getChildFragmentManager(), "develTimePicker");
        });

        ImageButton dateButton = view.findViewById(R.id.datePickerButton);
        dateButton.setOnClickListener(viewObj -> openDatePicker());
        Button saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(viewObj -> onSave());

        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnFormSubmitListener) {
            mListener = (OnFormSubmitListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFormSubmitListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onTimeSelected(String time, int buttonId) {
        switch (buttonId) {
            case R.id.develTimePickerButton:
                develTimeText.setText(time);
                break;
            case R.id.fixTimeAPickerButton:
                fixTimeAText.setText(time);
                break;
            case R.id.fixTimeBPickerButton:
                fixTimeBText.setText(time);
                break;
            case R.id.stopTimePickerButton:
                stopBathTimeText.setText(time);
                break;
            case R.id.rinseTimeButton:
                rinseTimeText.setText(time);
                break;
            case R.id.washTimeButton:
                washTimeText.setText(time);
                break;
            case R.id.fixRemovalTimeButton:
                fixRemovalTimeText.setText(time);
                break;
            case R.id.startTimeButton:
                agitationStartTimeText.setText(time);
                break;
            case R.id.furtherTimeButton:
                agitationFurtherTimeText.setText(time);
                break;
            case R.id.repeatTimeButton:
                agitationRepeatTimeText.setText(time);
                break;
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

    public void setTemperature(String value) {
        temperatureText.setText(value);
    }

    @Override
    protected EditText getDateTextField() {
        return dateText;
    }

    private void onSave() {
        viewModel.save();
        if (mListener != null) {
            mListener.onFormSubmit(viewModel.getLiveDevelopmentInfo().getValue());
        }
    }

    private void openDatePicker() {
        DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
        if(info != null) {
            Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
            DatePickerDialog dpd = createDatePicker(date);
            dpd.show(getActivity().getSupportFragmentManager(), "DatePickerDialog");
        }
    }

    private void openTimePicker() {
        DevelopmentInfo info = viewModel.getLiveDevelopmentInfo().getValue();
        Calendar date = DateUtil.calendarFromTimeMillis(info.getCreated());
        TimePickerDialog dpd = createTimePicker(date);
        dpd.show(getActivity().getSupportFragmentManager(), "TimePickerDialog");
    }

    private void extractExtra() {
        Bundle extras = getActivity().getIntent().getExtras();
        if (extras != null) {
            filmId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
            defaultIso = getActivity().getIntent().getStringExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO);
        }
    }

    private List<String> createDilutionList() {
        List<String> list = new ArrayList<>();
        list.add("stock");
        for (int i=1; i<=100; i++) {
            list.add("1 + "+i);
        }
        return list;
    }

    private ArrayAdapter<CharSequence> createSpinnerAdapter(List<? extends HasTitle> options) {
//        List<String> values = new ArrayList<>();
//        values.add("");
        List<String> values = DataUtil.collectTitles(options);
        ArrayAdapter<CharSequence> adapter =
                new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

}
