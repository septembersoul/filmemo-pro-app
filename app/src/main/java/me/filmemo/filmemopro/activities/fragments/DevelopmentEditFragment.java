package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 24.03.2020.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.db.DevelopmentInfo;

/**
 * Edit form for film development information.<br/>
 * Activities that contain this fragment must implement the
 * {@link DevelopmentEditFragment.OnFormSubmitListener} interface
 * to handle interaction events.
 */
public class DevelopmentEditFragment extends Fragment implements DevelTimePickerDialogFragment.DevelTimePickerDialogListener {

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
    private String entryId;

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
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_development_edit, container, false);

        develTimeText = view.findViewById(R.id.develTimeText);
        temperatureText = view.findViewById(R.id.temperatureText);

        stopBathTimeText = view.findViewById(R.id.stopBathTimeText);
        fixTimeAText = view.findViewById(R.id.fixTimeAText);
        fixTimeBText = view.findViewById(R.id.fixTimeBText);

        washTimeText = view.findViewById(R.id.washTimeText);
        fixRemovalTimeText = view.findViewById(R.id.fixRemovalTimeText);
        rinseTimeText = view.findViewById(R.id.rinseTimeText);

        agitationStartTimeText = view.findViewById(R.id.startTimeText);
        agitationFurtherTimeText = view.findViewById(R.id.furtherTimeText);
        agitationRepeatTimeText = view.findViewById(R.id.repeatTimeText);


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

        return view;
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

    public void setTemperature(String value) {
        temperatureText.setText(value);
    }

    private void extractExtra() {
        Bundle extras = getActivity().getIntent().getExtras();
        if (extras != null) {
            entryId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
        }
    }

}
