package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.DevelopmentEditFragment;
import me.filmemo.filmemopro.db.DevelopmentInfo;

public class EditDevelopmentActivity extends SecondaryDrawerActivity
        implements DevelopmentEditFragment.OnFormSubmitListener
{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.content_edit_development, getContentFrame());
    }

    @Override
    public void onFormSubmit(DevelopmentInfo object) {
        Intent replyIntent = new Intent();
//        replyIntent.putExtra(StdExtras.EXTRA_OBJ, filmRoll);
        setResult(RESULT_OK, replyIntent);
        finish();
    }

}
