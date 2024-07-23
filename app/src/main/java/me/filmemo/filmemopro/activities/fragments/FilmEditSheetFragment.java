package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 10.12.2023.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputLayout;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentFilmEditFormBinding;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.model.FilmEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;
import me.filmemo.filmemopro.util.PredefinedFilmItem;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Shows editing form for film rolls.
 */
public class FilmEditSheetFragment extends BottomSheetDialogFragmentWithDatePicker
        implements PredefinedFilmsDialogFragment.PredefinedFilmsDialogListener {

    public static final String ARG_ID = "id";

    //private TextInputLayout typeSelect;
    //private TextInputLayout cameraSelect;
    private TextInputLayout descriptionText;
    private TextInputLayout brandText;
    private TextInputLayout isoText;
    private TextInputLayout dateText;

//    private FilmEditForm.OnFormSubmitListener mListener;
    private FilmEditViewModel viewModel;
    private String filmId;
    private boolean saveClicked = false;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            filmId = getArguments().getString(ARG_ID);
        }
        //Resources resources = getResources();
        //List<String> filmTypes = Arrays.asList(resources.getStringArray(R.array.filmTypes));
        viewModel = new ViewModelProvider(this).get(FilmEditViewModel.class);
//        viewModel.setFilm(film);
        viewModel.init(filmId);
        //viewModel.setFilmTypes(filmTypes);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        FragmentFilmEditFormBinding binding = DataBindingUtil.inflate(inflater, R.layout.fragment_film_edit_form, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveFilm().observe(getViewLifecycleOwner(), filmRoll -> binding.setModel(viewModel));
//        binding.setModel(viewModel);
        View view = binding.getRoot();
        dateText = view.findViewById(R.id.dateTimeText);
        isoText = view.findViewById(R.id.editIso);
        descriptionText = view.findViewById(R.id.editDesc);
        brandText = view.findViewById(R.id.editFilmBrand);
        //typeSelect = view.findViewById(R.id.spinnerFilmType);
        //cameraSelect = view.findViewById(R.id.spinnerCamera);
        Button saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(viewObj -> onSave());
        ImageButton dateButton = view.findViewById(R.id.datePickerButton);
        dateButton.setOnClickListener(viewObj -> openDatePicker());

        view.findViewById(R.id.buttonPredefFilms).setOnClickListener(v -> {
            var filmSelectFragment = PredefinedFilmsDialogFragment.getInstance();
            filmSelectFragment.setListener(this);
            filmSelectFragment.show(getChildFragmentManager(), "filmSelect");
        });

        viewModel.getCameraList().observe(getViewLifecycleOwner(), cameras -> {
            ArrayAdapter<String> cameraSpinAdapter = new NoFilterArrayAdapter(
                    requireContext(),
                    R.layout.spinner_text_view,
                    DataUtil.collectTitles(cameras)
            );
            var cameraList = (AutoCompleteTextView)binding.spinnerCamera.getEditText();
            if (cameraList != null) {
                cameraList.setAdapter(cameraSpinAdapter);
            }
        });

        ArrayAdapter<String> typeSpinAdapter = new NoFilterArrayAdapter(
                requireContext(),
                R.layout.spinner_text_view,
                Arrays.asList(getResources().getStringArray(R.array.filmTypes))
        );
        var typeList = (AutoCompleteTextView)binding.spinnerFilmType.getEditText();
        if (typeList != null) {
            typeList.setAdapter(typeSpinAdapter);
        }

        return view;
    }

    public void setFilmBrand(String val) {
        brandText.getEditText().setText(val);
        brandText.setError(null);
    }

    public void setIso(int iso) {
        isoText.getEditText().setText(String.valueOf(iso));
        isoText.setError(null);
    }

    private void openDatePicker() {
        if (getActivity() != null) {
            FilmRoll film = viewModel.getLiveFilm().getValue();
            if (film != null) {
                Calendar date = DateUtil.calendarFromTimeMillis(film.getCreated());
                DatePickerDialog dpd = getDatePickerManager().createDatePicker(date);
                dpd.show(getActivity().getSupportFragmentManager(), "DatePickerDialog");
            }
        }
    }

    private void openTimePicker() {
        if (getActivity() != null) {
            FilmRoll film = viewModel.getLiveFilm().getValue();
            if (film != null) {
                Calendar date = DateUtil.calendarFromTimeMillis(film.getCreated());
                TimePickerDialog dpd = getDatePickerManager().createTimePicker(date);
                dpd.show(getActivity().getSupportFragmentManager(), "TimePickerDialog");
            }
        }
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        FilmRoll film = viewModel.getLiveFilm().getValue();
        if(film!=null) {
            Calendar date = DateUtil.calendarFromTimeMillis(film.getCreated());
            date.set(Calendar.YEAR, year);
            date.set(Calendar.MONTH, monthOfYear);
            date.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeText(date, film.getTimeZoneId());
            openTimePicker();
        }
    }

    @Override
    public void onTimeSet(TimePickerDialog view, int hourOfDay, int minute, int second) {
        FilmRoll film = viewModel.getLiveFilm().getValue();
        if(film!=null) {
            Calendar date = DateUtil.calendarFromTimeMillis(film.getCreated());
            date.set(Calendar.HOUR_OF_DAY, hourOfDay);
            date.set(Calendar.MINUTE, minute);
            date.set(Calendar.SECOND, second);
            updateDateTimeText(date, film.getTimeZoneId());
        }
    }

    @Override
    protected TextView getDateTextField() {
        return dateText.getEditText();
    }

    private synchronized void onSave() {
        if(!saveClicked && validateFields()) {
            saveClicked = true;
            viewModel.updateOrCreateFilm(new DefaultDataSaveTaskListener(getContext()));
//            if (mListener != null) {
//                mListener.onFormSubmit(viewModel.getLiveFilm().getValue());
//            }
            saveClicked = false;
            dismiss();
        }
    }

    private boolean validateFields() {
        boolean valid = true;
        List<TextInputLayout> requiredText = Arrays.asList(isoText, descriptionText, brandText);
        for (TextInputLayout view : requiredText) {
            if (StringUtil.isBlank(view.getEditText().getText())) {
                view.setError(getString(R.string.error_empty_field));
                valid = false;
            }
        }
        return valid;
    }

    @Override
    public void onFilmSelected(String brand, PredefinedFilmItem film) {
        setFilmBrand(brand + " " + film.getName());
        setIso(film.getIso());
    }

}
