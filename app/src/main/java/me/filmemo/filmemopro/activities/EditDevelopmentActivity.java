package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.FragmentManager;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.devel.DevelEditFragment;
import me.filmemo.filmemopro.db.DevelopmentInfo;

public class EditDevelopmentActivity extends SecondaryDrawerActivity
        implements DevelEditFragment.OnFormSubmitListener
{

    public static final String EXTRA_DEFAULT_ISO = "me.filmemo.filmemopro.activities.EditDevelopmentActivity.EXTRA_DEFAULT_ISO";

    private DevelEditFragment fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.content_edit_development, getContentFrame());

        FragmentManager fm = getSupportFragmentManager();
        fragment = (DevelEditFragment) fm.findFragmentById(R.id.fragmentDevelopmentEditForm);
    }

    @Override
    public void onFormSubmit(DevelopmentInfo object) {
        Intent replyIntent = new Intent();
//        replyIntent.putExtra(StdExtras.EXTRA_OBJ, filmRoll);
        setResult(RESULT_OK, replyIntent);
        finish();
    }

}
