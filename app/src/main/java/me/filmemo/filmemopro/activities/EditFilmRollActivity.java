package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.FragmentManager;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.FilmEditForm;
import me.filmemo.filmemopro.activities.fragments.PredefinedFilmsDialogFragment;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.util.PredefinedFilmItem;

@Deprecated
public class EditFilmRollActivity extends SecondaryDrawerActivity
        implements FilmEditForm.OnFormSubmitListener, PredefinedFilmsDialogFragment.PredefinedFilmsDialogListener
{

    private static final String TAG = "EditFilmRollActivity";

    private FilmEditForm fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getLayoutInflater().inflate(R.layout.content_edit_film_roll, getContentFrame());

        FragmentManager fm = getSupportFragmentManager();
        fragment = (FilmEditForm) fm.findFragmentById(R.id.editFilmFormFragment);
    }

    @Override
    public void onFormSubmit(FilmRoll filmRoll) {
        Intent replyIntent = new Intent();
//        replyIntent.putExtra(StdExtras.EXTRA_OBJ, filmRoll);
        setResult(RESULT_OK, replyIntent);
        finish();
    }

    @Override
    public void onFilmSelected(String brand, PredefinedFilmItem film) {
        fragment.setFilmBrand(brand + " " + film.getName());
        fragment.setIso(film.getIso());
    }

}
