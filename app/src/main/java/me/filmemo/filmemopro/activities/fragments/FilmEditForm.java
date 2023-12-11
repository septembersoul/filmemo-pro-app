package me.filmemo.filmemopro.activities.fragments;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentFilmEditFormBinding;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.model.FilmEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.StringUtil;


/**
 * Fragment which updates film data.
 *
 * Activities that contain this fragment must implement the
 * {@link OnFormSubmitListener} interface
 * to handle interaction events.
 * create an instance of this fragment.
 */
@Deprecated
public class FilmEditForm extends FragmentWithDatePicker {

    private Spinner typeSelect;
    private Spinner cameraSelect;
    private TextView descriptionText;
    private TextView brandText;
    private TextView isoText;
    private TextView dateText;

    private OnFormSubmitListener mListener;
    private FilmEditViewModel viewModel;
    private String filmId;
    private boolean saveClicked = false;

    public FilmEditForm() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extractExtra();
        Resources resources = getResources();
        List<String> filmTypes = Arrays.asList(resources.getStringArray(R.array.filmTypes));
        viewModel = new ViewModelProvider(this).get(FilmEditViewModel.class);
//        viewModel.setFilm(film);
        viewModel.init(filmId);
        viewModel.setFilmTypes(filmTypes);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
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
        typeSelect = view.findViewById(R.id.spinnerFilmType);
        cameraSelect = view.findViewById(R.id.spinnerCamera);
        Button saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(viewObj -> onSave());
        ImageButton dateButton = view.findViewById(R.id.datePickerButton);
        dateButton.setOnClickListener(viewObj -> openDatePicker());

        view.findViewById(R.id.buttonPredefFilms).setOnClickListener(v -> {
            PredefinedFilmsDialogFragment newFragment = PredefinedFilmsDialogFragment.getInstance();
            newFragment.show(getChildFragmentManager(), "filmSelect");
        });

        viewModel.getCameraList().observe(getViewLifecycleOwner(), cameras -> {
            ArrayAdapter<String> cameraSpinAdapter = new ArrayAdapter<>(
                    getContext(),
                    android.R.layout.simple_spinner_item,
                    DataUtil.collectTitles(cameras)
            );
            cameraSpinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            cameraSelect.setAdapter(cameraSpinAdapter);
            cameraSelect.setSelection(viewModel.getCameraSelection());
        });

        ArrayAdapter<CharSequence> typeSpinAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.filmTypes, android.R.layout.simple_spinner_item);
        typeSpinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSelect.setAdapter(typeSpinAdapter);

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

    public void setFilmBrand(String val) {
        brandText.setText(val);
        brandText.setError(null);
    }

    public void setIso(int iso) {
        isoText.setText(String.valueOf(iso));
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
        return dateText;
    }

    private synchronized void onSave() {
        if(!saveClicked && validateFields()) {
            saveClicked = true;
            viewModel.updateOrCreateFilm(new DefaultDataSaveTaskListener(getContext()));
            if (mListener != null) {
                mListener.onFormSubmit(viewModel.getLiveFilm().getValue());
            }
            saveClicked = false;
        }
    }

    private boolean validateFields() {
        boolean valid = true;
        List<TextView> requiredText = Arrays.asList(isoText, descriptionText, brandText);
        for (TextView view : requiredText) {
            if (StringUtil.isBlank(view.getText())) {
                view.setError(getString(R.string.error_empty_field));
                valid = false;
            }
        }
        return valid;
    }

    private void extractExtra() {
        if (getActivity() != null) {
            Bundle extras = getActivity().getIntent().getExtras();
            if (extras != null) {
                filmId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
            }
        }
    }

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
        void onFormSubmit(FilmRoll filmRoll);
    }

}
