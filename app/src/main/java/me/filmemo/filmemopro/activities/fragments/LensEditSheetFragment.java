package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 08.10.2023.
 */

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.model.LensEditViewModel;
import me.filmemo.filmemopro.util.StringUtil;

public class LensEditSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_LENS_ID = "id";

    private String lensId;
    private EditText lensBrand;
    private EditText lensDesc;
    private EditText lensTitle;
    private EditText focus1;
    private EditText focus2;
    private Spinner apert1;
    private Spinner apert2;
    private Button saveButton;
    private CheckBox zoom;
    private int initValCounter;
    private LensEditViewModel model;
//    private List<Lens> existentLenses;

    private ResultListener<Boolean> resultListener;

    public void setResultListener(ResultListener<Boolean> resultListener) {
        this.resultListener = resultListener;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        //super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.content_edit_lens, container, false);

        lensBrand = view.findViewById(R.id.lensModel);
        lensDesc = view.findViewById(R.id.lensDesc);
        lensTitle = view.findViewById(R.id.lensTitle);
        focus1 = view.findViewById(R.id.focus1);
        focus2 = view.findViewById(R.id.focus2);
        saveButton = view.findViewById(R.id.lensSave);

        apert1 = view.findViewById(R.id.apert1);
        apert2 = view.findViewById(R.id.apert2);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.apertures, R.layout.spinner_text_view);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        apert1.setAdapter(adapter);
        apert2.setAdapter(adapter);
        zoom = view.findViewById(R.id.zoomCheck);
        setupListeners(view);

        lensId = getArguments() != null ? getArguments().getString(ARG_LENS_ID) : "";
        model = new ViewModelProvider(this).get(LensEditViewModel.class);
        model.init(lensId);
        model.getLens().observe(this, lens -> {
            if(lens != null) {
                if (!StringUtil.isBlank(lensId)) {
                    // Edit lens
                    //setTitle(R.string.edit_lens);
                    if(lens.getZoom() == 0) initValCounter = 3; // model + a1 + f1
                    else initValCounter = 6; //model + f1 + a1 + f2 + a2 + zoom
                } else {
                    // Add new lens
                    //setTitle(R.string.add_lens);
                    initValCounter = 1; // a1
                }
                populateData();
            }
        });

        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        updateLens();
    }

    private void setupListeners(View view) {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(initValCounter <= 0) lensTitle.setText(generateTitle());
                initValCounter--;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        lensBrand.addTextChangedListener(textWatcher);
        focus1.addTextChangedListener(textWatcher);
        focus2.addTextChangedListener(textWatcher);

        AdapterView.OnItemSelectedListener onItemSelectedListener = new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                if(initValCounter <= 0) lensTitle.setText(generateTitle());
                initValCounter--;
            }

            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        };
        apert1.setOnItemSelectedListener(onItemSelectedListener);
        apert2.setOnItemSelectedListener(onItemSelectedListener);

        View groupFocus2 = view.findViewById(R.id.groupFocus2);
        zoom.setOnCheckedChangeListener((b, checked) -> {
            if(initValCounter <= 0) lensTitle.setText(generateTitle());
            initValCounter--;
            if (checked) {
                groupFocus2.setVisibility(View.VISIBLE);
            } else {
                groupFocus2.setVisibility(View.GONE);
            }
        });

        saveButton.setOnClickListener(viewObj -> onSave());
    }

    private void onSave() {
        if (validateFields() && model.getLens().getValue() != null) {
            saveData();
            if (resultListener != null)
                resultListener.onResult(true);
            dismiss();
        }
    }

    private boolean validateFields() {
        boolean valid = true;
        if (StringUtil.isBlank(lensBrand.getText())) {
            lensBrand.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (StringUtil.isBlank(lensTitle.getText())) {
            lensTitle.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (StringUtil.isBlank(focus1.getText())) {
            focus1.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (zoom.isChecked() && StringUtil.isBlank(focus2.getText())) {
            focus2.setError(getString(R.string.error_empty_field));
            valid = false;
        }
//        if (existentLenses != null) {
//            for (Lens l : existentLenses) {
//                if ((lens == null || !l.getId().equals(lens.getId()))
//                        && l.getTitle().equals(lensTitle.getText().toString().trim())) {
//                    lensTitle.setError(getString(R.string.error_lens_title_exists));
//                    valid = false;
//                    break;
//                }
//            }
//        }
        return valid;
    }

    private void saveData() {
        updateLens();
        model.saveLens();
    }

    private void updateLens() {
        Lens lens = model.getLens().getValue();
        if(lens != null) {
            lens.setTitle(lensTitle.getText().toString().trim());
            lens.setModel(lensBrand.getText().toString());
            lens.setZoom(zoom.isChecked() ? 1 : 0);
            lens.setDescription(lensDesc.getText().toString().trim());
            lens.setFocus1(focus1.getText().toString().trim());
            lens.setApt1(apert1.getSelectedItem().toString().trim());
            if (zoom.isChecked()) {
                lens.setFocus2(focus2.getText().toString().trim());
                lens.setApt2(apert2.getSelectedItem().toString().trim());
            } else {
                lens.setFocus2("");
                lens.setApt2("");
            }
        }
    }

    private void populateData() {
        Lens lens = model.getLens().getValue();
        if (lens != null) {
            lensTitle.setText(lens.getTitle());
            lensBrand.setText(lens.getModel());
            lensDesc.setText(lens.getDescription());
            zoom.setChecked(lens.getZoom() == 1);
            focus1.setText(lens.getFocus1());
            apert1.setSelection(((ArrayAdapter) apert1.getAdapter()).getPosition(lens.getApt1()));
            if (lens.getZoom() == 1) {
                focus2.setText(lens.getFocus2());
                apert2.setSelection(((ArrayAdapter) apert2.getAdapter()).getPosition(lens.getApt2()));
            }
        }
    }

    private String generateTitle() {
        String model = lensBrand.getText().toString().trim();
        List<String> strings = Arrays.asList(model, formatFocus(), formatAperture());
        return TextUtils.join(" ", strings);
    }

    private String formatFocus() {
        String f1 = focus1.getText().toString().trim();
        String f2 = focus2.getText().toString().trim();
        boolean isZoom = zoom.isChecked();
        if (!isZoom) {
            if (!StringUtil.isBlank(f1)) return f1 + "mm";
            return "";
        }

        if (StringUtil.isBlank(f2) || f1.equals(f2)) {
            return f1 + "mm";
        }
        return f1 + "-" + f2 + "mm";
    }

    private String formatAperture() {
        String a1 = "", a2 = "";
        if(apert1.getSelectedItem() != null) {
            a1 = apert1.getSelectedItem().toString();
        }
        if(apert2.getSelectedItem() != null) {
            a2 = apert2.getSelectedItem().toString();
        }
        boolean isZoom = zoom.isChecked();
        if (!isZoom) {
            if (!StringUtil.isBlank(a1)) return "f/" + a1;
            return "";
        }

        if (StringUtil.isBlank(a2) || a1.equals(a2)) {
            return "f/" + a1;
        }
        return "f/" + a1 + "-" + a2;
    }

}
