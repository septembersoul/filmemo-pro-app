package me.filmemo.filmemopro.activities.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.vectordrawable.graphics.drawable.ArgbEvaluator;

import com.google.android.material.textfield.TextInputLayout;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;
import com.wdullaer.materialdatetimepicker.time.TimePickerDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import me.filmemo.filmemopro.HasTitle;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentFrameEditFormBinding;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.model.FrameEditViewModel;
import me.filmemo.filmemopro.util.DataUtil;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Fragment with frame edit form.
 */
public class FrameEditForm extends FragmentWithDatePicker {

    private FrameEditViewModel viewModel;
    private TextInputLayout shutterSpeed;
    private TextInputLayout focalLength;
    private TextInputLayout cameraSelect;
    private TextInputLayout lensSelect;
    private View root;
    private FragmentFrameEditFormBinding binding;
    private List<AutoCompleteTextView> filters;
    private boolean bgAnimationRunning = false;

//    private OnFragmentInteractionListener mListener;

    public FrameEditForm() {
        // Required empty public constructor
    }

    public Frame getFrame() {
        return viewModel.getLiveFrame().getValue();
    }

    public void setFrame(Frame frame) {
        viewModel.setFrame(frame);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(FrameEditViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_frame_edit_form, container, false
        );
        // Required to updateCurrentFilm UI with LiveData
        binding.setLifecycleOwner(getViewLifecycleOwner());

        filters = Arrays.asList(binding.filter1Auto, binding.filter2Auto,
                binding.filter3Auto, binding.filter4Auto);

        root = binding.getRoot();
        shutterSpeed = root.findViewById(R.id.textShutter);
        focalLength = root.findViewById(R.id.textFocus);
        cameraSelect = root.findViewById(R.id.selectCamera);
        lensSelect = root.findViewById(R.id.selectLens);

        // Set model only when object is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveFrame().observe(getViewLifecycleOwner(), object -> {
            binding.setModel(viewModel);
            updateFilterSelection();
        });

        //setOnItemSelectedListener() does not work. Thanks, Google.
        binding.lensAuto.setOnItemClickListener(
                (adapterView, view, position, id) -> {
                    List<Lens> lenses = viewModel.getLenses().getValue();
                    if (lenses != null) {
                        Lens lensObject = lenses.get(position);
                        onLensSelected(lensObject);
                    }
                }
        );

        for (AutoCompleteTextView filter : filters) {
            filter.setOnItemClickListener((adapterView, view, position, id) -> updateFilterProperty());
        }

        binding.dateTimeButton.setOnClickListener(viewObj -> openDatePicker());

        viewModel.getCameras().observe(getViewLifecycleOwner(), cameraList -> {
            applyAdapter(cameraList, binding.cameraAuto, false);
        });
        viewModel.getLenses().observe(getViewLifecycleOwner(), lenses -> {
            applyAdapter(lenses, binding.lensAuto, false);
        });

        var apertureAdapter = new NoFilterArrayAdapter<>(
                requireContext(),
                R.layout.spinner_text_view,
                Arrays.asList(getResources().getStringArray(R.array.apertures))
        );
        binding.apertureAuto.setAdapter(apertureAdapter);

        viewModel.getFilters().observe(getViewLifecycleOwner(), filters -> {
            applyAdapter(filters, binding.filter1Auto, true);
            applyAdapter(filters, binding.filter2Auto, true);
            applyAdapter(filters, binding.filter3Auto, true);
            applyAdapter(filters, binding.filter4Auto, true);
        });

        binding.buttonShutterShort.setOnClickListener(v -> {
            ShutterShortDialogFragment newFragment = ShutterShortDialogFragment.getInstance(
                    shutterSpeed.getEditText().getText().toString()
            );
            newFragment.show(getChildFragmentManager(), "shutterShort");
        });
        binding.buttonShutterLong.setOnClickListener(v -> {
            ShutterLongDialogFragment newFragment = ShutterLongDialogFragment.getInstance(
                    shutterSpeed.getEditText().getText().toString()
            );
            newFragment.show(getChildFragmentManager(), "shutterLong");
        });

        return root;
    }

    @Override
    public void onDetach() {
        super.onDetach();
//        mListener = null;
    }

    //@Override
    public void onLensSelected(Lens lens) {
        if (lens != null && lens.getZoom() == 0) {
            // Set default focal length if the lens is not zoom.
            String f = !StringUtil.isBlank(lens.getFocus1()) ? lens.getFocus1() : lens.getFocus2();
            focalLength.getEditText().setText(f);
            focalLength.setError(null);
        }
    }

    public void setShutterSpeed(String newValue) {
        shutterSpeed.setError(null);
        shutterSpeed.getEditText().setText(newValue);
    }

    public boolean validateFields() {
        boolean valid = true;
        List<TextInputLayout> requiredText = Arrays.asList(shutterSpeed, focalLength, cameraSelect, lensSelect);
        for (TextInputLayout view : requiredText) {
            if (StringUtil.isBlank(view.getEditText().getText())) {
                view.setError(getString(R.string.error_empty_field));
                valid = false;
            }
        }
        return valid;
    }

    public void startColorAnimation(boolean error) {
        if (!bgAnimationRunning) {
            bgAnimationRunning = true;
            int startColor = root.getSolidColor();
            int endColor = !error ? getResources().getColor(R.color.bgSuccess) : getResources().getColor(R.color.bgError);
            ValueAnimator anim = ObjectAnimator.ofInt(root, "backgroundColor", startColor, endColor);
            anim.setDuration(400);
            anim.setEvaluator(new ArgbEvaluator());
            anim.setRepeatCount(1);
            anim.setRepeatMode(ValueAnimator.REVERSE);
            anim.setInterpolator(new DecelerateInterpolator(2.5f));
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
//                    root.setBackgroundColor(startColor);
                    bgAnimationRunning = false;
                }
            });
            anim.start();
        }
    }

    ///////////////////////////////////////////

    /**
     * Updates selected item for all filter select boxes.
     */
    private void updateFilterSelection() {
        if(getFrame() != null) {
            List<String> filterList = new ArrayList<>(0);
            String filtersStr = getFrame().getFilters();
            if(filtersStr != null) {
                // If filtersStr is empty split array will contain single element with empty string
                String[] split = filtersStr.split(Frame.FILTER_DELIMITER_REGEX, -1);
                filterList = Arrays.asList(split);
            }

            for (int i=0; i < filters.size(); i++) {
                if (filterList.size() >= i+1) {
                    filters.get(i).setText(filterList.get(i));
                } else {
                    filters.get(i).setText("");
                }
            }
        }
    }

    /**
     * Updates "filters" property in the frame object.
     */
    private void updateFilterProperty() {
        if(getFrame() != null) {
            List<String> selectedFilters = new ArrayList<>();
            for (AutoCompleteTextView filter : filters) {
                selectedFilters.add(filter.getText().toString());
            }
            String value = TextUtils.join(Frame.FILTER_DELIMITER, selectedFilters);
            if(!getFrame().getFilters().equals(value)) {
                getFrame().setFilters(value);
            }
        }
    }

    private void applyAdapter(List<? extends HasTitle> options, AutoCompleteTextView input, boolean withEmptyValue) {
        List<String> strings = DataUtil.collectTitles(options);
        if (withEmptyValue) strings.add(0, "");
        ArrayAdapter<String> adapter = new NoFilterArrayAdapter<>(
                requireContext(), R.layout.spinner_text_view, strings
        );
        input.setAdapter(adapter);
    }

    private void openDatePicker() {
        Frame frame = viewModel.getLiveFrame().getValue();
        if (frame != null) {
            Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
            DatePickerDialog dpd = getDatePickerManager().createDatePicker(date);
            dpd.show(requireActivity().getSupportFragmentManager(), "DatePickerDialog");
        }
    }

    private void openTimePicker() {
        Frame frame = viewModel.getLiveFrame().getValue();
        Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
        TimePickerDialog dpd = getDatePickerManager().createTimePicker(date);
        dpd.show(requireActivity().getSupportFragmentManager(), "TimePickerDialog");
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        Frame frame = viewModel.getLiveFrame().getValue();
        if (frame != null) {
            Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
            date.set(Calendar.YEAR, year);
            date.set(Calendar.MONTH, monthOfYear);
            date.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeText(date, frame.getTimeZoneId());
            openTimePicker();
        }
    }

    @Override
    public void onTimeSet(TimePickerDialog view, int hourOfDay, int minute, int second) {
        Frame frame = viewModel.getLiveFrame().getValue();
        if (frame != null) {
            Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
            date.set(Calendar.HOUR_OF_DAY, hourOfDay);
            date.set(Calendar.MINUTE, minute);
            date.set(Calendar.SECOND, second);
            updateDateTimeText(date, frame.getTimeZoneId());
        }
    }

    @Override
    protected TextView getDateTextField() {
        return binding.dateTimeButton;
    }

}
