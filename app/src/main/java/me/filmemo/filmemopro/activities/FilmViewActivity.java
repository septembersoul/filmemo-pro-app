package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentFilmViewBinding;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.model.FilmViewModel;

public class FilmViewActivity extends SecondaryDrawerActivity {

    private FilmViewModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        ActivityFilmViewBinding binding = DataBindingUtil
//                .setContentView(this, R.layout.activity_film_view);
//        binding.setLifecycleOwner(this);
//        setContentView(binding.getRoot());

        ContentFilmViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_film_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        model = new ViewModelProvider(this).get(FilmViewModel.class);
        Bundle extras = getIntent().getExtras();
        if(extras != null) {
            String filmId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
            model.setFilmId(filmId);
            model.getLiveFilm().observe(this, filmRoll -> model.onFilmLoaded());
        }
        binding.setModel(model);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_entry_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        //noinspection SimplifiableIfStatement
        FilmRoll film = model.getLiveFilm().getValue();
        if (id == R.id.edit && film != null) {
            Intent intent = new Intent(FilmViewActivity.this, EditFilmRollActivity.class);
            intent.putExtra(StdExtras.EXTRA_ID, film.getId());
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Dispatch incoming result to the correct fragment.
     *
     * @param requestCode
     * @param resultCode
     * @param data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK) {
            Toast.makeText(
                    getApplicationContext(),
                    R.string.mess_data_saved,
                    Toast.LENGTH_LONG).show();
        }
    }

}
