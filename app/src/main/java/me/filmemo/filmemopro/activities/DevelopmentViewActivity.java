package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentDevelopmentViewBinding;
import me.filmemo.filmemopro.model.DevelopmentInfoViewModel;

public class DevelopmentViewActivity extends SecondaryDrawerActivity {

    private String filmId;
    private DevelopmentInfoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ContentDevelopmentViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_development_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        viewModel = new ViewModelProvider(this).get(DevelopmentInfoViewModel.class);
        filmId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        viewModel.init(filmId);
        binding.setModel(viewModel);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_entry_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        //noinspection SimplifiableIfStatement
        if (id == R.id.edit) {
            Intent intent = new Intent(DevelopmentViewActivity.this, EditDevelopmentActivity.class);
            intent.putExtra(StdExtras.EXTRA_ID, filmId);
            intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, "0");
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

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
