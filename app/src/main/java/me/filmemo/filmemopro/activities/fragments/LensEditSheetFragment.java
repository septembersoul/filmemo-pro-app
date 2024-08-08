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
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.model.LensEditViewModel;
import me.filmemo.filmemopro.util.NoFilterArrayAdapter;
import me.filmemo.filmemopro.util.StringUtil;

public class LensEditSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_LENS_ID = "id";

    private String lensId;
    private TextInputLayout lensBrand;
    private TextInputLayout lensDesc;
    private TextInputLayout lensTitle;
    private TextInputLayout focus1;
    private TextInputLayout focus2;
    private AutoCompleteTextView apert1;
    private AutoCompleteTextView apert2;
    private Button saveButton;
    private SwitchMaterial zoom;
    private int initValCounter;
    private LensEditViewModel model;
//    private List<Lens> existentLenses;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        //super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.fragment_edit_lens_form, container, false);

        lensBrand = view.findViewById(R.id.lensModel);
        lensDesc = view.findViewById(R.id.lensDesc);
        lensTitle = view.findViewById(R.id.lensTitle);
        focus1 = view.findViewById(R.id.focus1);
        focus2 = view.findViewById(R.id.focus2);
        saveButton = view.findViewById(R.id.lensSave);

        apert1 = view.findViewById(R.id.apertureSelect1);
        apert2 = view.findViewById(R.id.apertureSelect2);

        ArrayAdapter<CharSequence> adapter = NoFilterArrayAdapter.createFromResource(requireContext(),
                R.array.apertures, R.layout.spinner_text_view);
        //adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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
                if(initValCounter <= 0) Objects.requireNonNull(lensTitle.getEditText()).setText(generateTitle());
                initValCounter--;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        Objects.requireNonNull(lensBrand.getEditText()).addTextChangedListener(textWatcher);
        Objects.requireNonNull(focus1.getEditText()).addTextChangedListener(textWatcher);
        Objects.requireNonNull(focus2.getEditText()).addTextChangedListener(textWatcher);

        apert1.addTextChangedListener(textWatcher);
        apert2.addTextChangedListener(textWatcher);

        View groupFocus2 = view.findViewById(R.id.groupFocus2);
        zoom.setOnCheckedChangeListener((b, checked) -> {
            if(initValCounter <= 0) Objects.requireNonNull(lensTitle.getEditText()).setText(generateTitle());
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
            dismiss();
        }
    }

    private boolean validateFields() {
        boolean valid = true;
        if (StringUtil.isBlank(lensBrand.getEditText().getText())) {
            lensBrand.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (StringUtil.isBlank(lensTitle.getEditText().getText())) {
            lensTitle.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (StringUtil.isBlank(focus1.getEditText().getText())) {
            focus1.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (zoom.isChecked() && StringUtil.isBlank(focus2.getEditText().getText())) {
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
        model.saveLens(new DefaultDataSaveTaskListener(getContext()));
    }

    private void updateLens() {
        Lens lens = model.getLens().getValue();
        if(lens != null) {
            lens.setTitle(lensTitle.getEditText().getText().toString().trim());
            lens.setModel(lensBrand.getEditText().getText().toString());
            lens.setZoom(zoom.isChecked() ? 1 : 0);
            lens.setDescription(lensDesc.getEditText().getText().toString().trim());
            lens.setFocus1(focus1.getEditText().getText().toString().trim());
            lens.setApt1(apert1.getText().toString());
            if (zoom.isChecked()) {
                lens.setFocus2(focus2.getEditText().getText().toString().trim());
                lens.setApt2(apert2.getText().toString());
            } else {
                lens.setFocus2("");
                lens.setApt2("");
            }
        }
    }

    private void populateData() {
        Lens lens = model.getLens().getValue();
        if (lens != null) {
            lensTitle.getEditText().setText(lens.getTitle());
            lensBrand.getEditText().setText(lens.getModel());
            lensDesc.getEditText().setText(lens.getDescription());
            zoom.setChecked(lens.getZoom() == 1);
            focus1.getEditText().setText(lens.getFocus1());
            apert1.setText(lens.getApt1(), false);
            if (lens.getZoom() == 1) {
                focus2.getEditText().setText(lens.getFocus2());
                apert2.setText(lens.getApt2(), false);
            }
        }
    }

    private String generateTitle() {
        String model = lensBrand.getEditText().getText().toString().trim();
        List<String> strings = Arrays.asList(model, formatFocus(), formatAperture());
        return TextUtils.join(" ", strings);
    }

    private String formatFocus() {
        String f1 = focus1.getEditText().getText().toString().trim();
        String f2 = focus2.getEditText().getText().toString().trim();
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
        var a1 = apert1.getText().toString();
        var a2 = apert2.getText().toString();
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
