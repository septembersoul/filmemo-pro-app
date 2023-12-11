package me.filmemo.filmemopro.activities.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.vectordrawable.graphics.drawable.ArgbEvaluator;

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
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Fragment with frame edit form.
 */
public class FrameEditForm extends FragmentWithDatePicker
        implements FrameEditViewModel.OnLensSelectedListener
{

    private FrameEditViewModel viewModel;
    private TextView shutterSpeed;
    private TextView focalLength;
    private Spinner cameraSelect;
    private Spinner lensSelect;
    private View root;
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        FragmentFrameEditFormBinding binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_frame_edit_form, container, false
        );
        // Required to updateCurrentFilm UI with LiveData
        binding.setLifecycleOwner(getActivity());
        // Set model only when object is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveFrame().observe(getViewLifecycleOwner(), object -> binding.setModel(viewModel));

        root = binding.getRoot();
        shutterSpeed = root.findViewById(R.id.textShutter);
        focalLength = root.findViewById(R.id.textFocus);
        cameraSelect = root.findViewById(R.id.selectCamera);
        lensSelect = root.findViewById(R.id.selectLens);

        TextView dateText = root.findViewById(R.id.dateTimeText);
        dateText.setOnClickListener(viewObj -> openDatePicker());

        viewModel.getCameras().observe(getViewLifecycleOwner(), cameraList -> {
            viewModel.setCamerasAdapter(createSpinnerAdapter(cameraList));
            viewModel.updateCameraSelection();
        });
        viewModel.getLenses().observe(getViewLifecycleOwner(), lenses -> {
            viewModel.setLensesAdapter(createSpinnerAdapter(lenses));
            viewModel.updateLensSelection();
        });

        ArrayAdapter<CharSequence> adapterApert = ArrayAdapter.createFromResource(getContext(),
                R.array.apertures, android.R.layout.simple_spinner_item);
        adapterApert.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        viewModel.setApertureAdapter(adapterApert);

        viewModel.getFilters().observe(getViewLifecycleOwner(), filters -> {
            viewModel.setFilter1Adapter(createSpinnerAdapter(filters));
            viewModel.setFilter2Adapter(createSpinnerAdapter(filters));
            viewModel.setFilter3Adapter(createSpinnerAdapter(filters));
            viewModel.setFilter4Adapter(createSpinnerAdapter(filters));
            viewModel.updateFilterSelection();
        });

        viewModel.setOnLensSelectedListener(this);

        root.findViewById(R.id.buttonShutterShort).setOnClickListener(v -> {
            ShutterShortDialogFragment newFragment = ShutterShortDialogFragment.getInstance(shutterSpeed.getText().toString());
            newFragment.show(getChildFragmentManager(), "shutterShort");
        });
        root.findViewById(R.id.buttonShutterLong).setOnClickListener(v -> {
            ShutterLongDialogFragment newFragment = ShutterLongDialogFragment.getInstance(shutterSpeed.getText().toString());
            newFragment.show(getChildFragmentManager(), "shutterLong");
        });

        return root;
    }

    @Override
    public void onDetach() {
        super.onDetach();
//        mListener = null;
    }

    @Override
    public void onLensSelected(Lens lens) {
        if(lens != null && lens.getZoom() == 0) {
            String f = !StringUtil.isBlank(lens.getFocus1()) ? lens.getFocus1() : lens.getFocus2();
            focalLength.setText(f);
            focalLength.setError(null);
        }
    }

    public void setShutterSpeed(String newValue) {
        shutterSpeed.setError(null);
        shutterSpeed.setText(newValue);
    }

    public boolean validateFields() {
        boolean valid = true;
        List<TextView> requiredText = Arrays.asList(shutterSpeed, focalLength);
        for (TextView view : requiredText) {
            if (StringUtil.isBlank(view.getText())) {
                view.setError(getString(R.string.error_empty_field));
                valid = false;
            }
        }
        List<Spinner> spinners = Arrays.asList(cameraSelect, lensSelect);
        for (Spinner view : spinners) {
            String text = view.getSelectedItem().toString();
            if (StringUtil.isBlank(text)) {
                ((TextView)view.getSelectedView()).setError(getString(R.string.error_empty_field));
                valid = false;
            }
        }
        return valid;
    }

    public void startColorAnimation(boolean error) {
        if(!bgAnimationRunning) {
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

    private ArrayAdapter<CharSequence> createSpinnerAdapter(List<? extends HasTitle> options) {
        List<String> values = new ArrayList<>();
        values.add("");
        values.addAll(DataUtil.collectTitles(options));
        ArrayAdapter<CharSequence> adapter =
                new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void openDatePicker() {
        Frame frame = viewModel.getLiveFrame().getValue();
        if(frame != null) {
            Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
            DatePickerDialog dpd = getDatePickerManager().createDatePicker(date);
            dpd.show(getActivity().getSupportFragmentManager(), "DatePickerDialog");
        }
    }

    private void openTimePicker() {
        Frame frame = viewModel.getLiveFrame().getValue();
        Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
        TimePickerDialog dpd = getDatePickerManager().createTimePicker(date);
        dpd.show(getActivity().getSupportFragmentManager(), "TimePickerDialog");
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        Frame frame = viewModel.getLiveFrame().getValue();
        if(frame!=null) {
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
        if(frame!=null) {
            Calendar date = DateUtil.calendarFromTimeMillis(frame.getCreated());
            date.set(Calendar.HOUR_OF_DAY, hourOfDay);
            date.set(Calendar.MINUTE, minute);
            date.set(Calendar.SECOND, second);
            updateDateTimeText(date, frame.getTimeZoneId());
        }
    }

    @Override
    protected TextView getDateTextField() {
        return null;
    }


    @Override
    protected void updateDateTimeText(Calendar date, String timeZone) {
        Frame frame = viewModel.getLiveFrame().getValue();
        if(frame != null) {
            frame.setCreated(date.getTimeInMillis());
            viewModel.getLiveFrame().postValue(frame);
        }
    }

}
