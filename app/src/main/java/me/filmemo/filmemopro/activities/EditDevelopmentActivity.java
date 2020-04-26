package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.FragmentManager;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.DevelTemperatureDialogFragment;
import me.filmemo.filmemopro.activities.fragments.DevelTimePickerDialogFragment;
import me.filmemo.filmemopro.activities.fragments.DevelopmentEditFragment;
import me.filmemo.filmemopro.db.DevelopmentInfo;

public class EditDevelopmentActivity extends SecondaryDrawerActivity
        implements DevelopmentEditFragment.OnFormSubmitListener,
        DevelTimePickerDialogFragment.DevelTimePickerDialogListener,
        DevelTemperatureDialogFragment.TemperatureSelectedListener
{

    public static final String EXTRA_DEFAULT_ISO = "me.filmemo.filmemopro.activities.EditDevelopmentActivity.EXTRA_DEFAULT_ISO";

    private DevelopmentEditFragment fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.content_edit_development, getContentFrame());

        FragmentManager fm = getSupportFragmentManager();
        fragment = (DevelopmentEditFragment) fm.findFragmentById(R.id.fragmentDevelopmentEditForm);
    }

    @Override
    public void onFormSubmit(DevelopmentInfo object) {
        Intent replyIntent = new Intent();
//        replyIntent.putExtra(StdExtras.EXTRA_OBJ, filmRoll);
        setResult(RESULT_OK, replyIntent);
        finish();
    }

    @Override
    public void onTimeSelected(String time, int buttonId) {
        fragment.onTimeSelected(time, buttonId);
    }

    @Override
    public void onTemperatureSelected(String value) {
        fragment.setTemperature(value);
    }
}
