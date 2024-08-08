package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.async.DefaultDataRemoveTaskListener;
import me.filmemo.filmemopro.databinding.ContentDevelopmentViewBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentInfoViewModel;

/**
 * Viewer activity for film development information.
 */
public class DevelopmentViewActivity extends SecondaryDrawerActivity {

    private String filmId;
    private DevelopmentInfoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ContentDevelopmentViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_development_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);

        viewModel = new ViewModelProvider(this).get(DevelopmentInfoViewModel.class);
        filmId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        viewModel.init(filmId, preferences);
        binding.setModel(viewModel);

        binding.getRoot().findViewById(R.id.editButton).setOnClickListener(v -> edit());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_dev_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.edit) {
            edit();
            return true;
        } else if (id == R.id.remove) {
            remove();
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

    private void edit() {
        Intent intent = new Intent(DevelopmentViewActivity.this, EditDevelopmentActivity.class);
        intent.putExtra(StdExtras.EXTRA_ID, filmId);
        intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, getIntent().getStringExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO));
        //TODO startActivityForResult deprecated
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
        }
    }

    private void remove() {
        LiveData<DevelopmentInfo> developmentInfoLiveData = viewModel.getDevelopmentInfoLiveData();
        if(developmentInfoLiveData != null && developmentInfoLiveData.getValue() != null) {
            Resources resources = getResources();
            new MaterialAlertDialogBuilder(this)
                    .setTitle(resources.getString(R.string.dlg_remove_dev_info))
                    .setMessage("")
                    .setIcon(R.drawable.mat_warning_24dp)
                    .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                        viewModel.delete(
                                developmentInfoLiveData.getValue(),
                                new DefaultDataRemoveTaskListener(getApplicationContext())
                        );
                        finish();
                    })
                    .setNegativeButton(android.R.string.no, null).show();
        }
    }

}
