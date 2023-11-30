package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.ChemistryEditForm;
import me.filmemo.filmemopro.db.Chemistry;

@Deprecated
public class EditChemistryActivity extends SecondaryDrawerActivity implements ChemistryEditForm.OnFormSubmitListener {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.content_edit_chemistry, getContentFrame());
//        FragmentManager fm = getSupportFragmentManager();
//        fragment = (ChemistryEditForm) fm.findFragmentById(R.id.editChemistryFragment);
    }

    @Override
    public void onFormSubmit(Chemistry chemistry) {
        Intent replyIntent = new Intent();
//        replyIntent.putExtra(StdExtras.EXTRA_OBJ, filmRoll);
        setResult(RESULT_OK, replyIntent);
        finish();
    }
}
