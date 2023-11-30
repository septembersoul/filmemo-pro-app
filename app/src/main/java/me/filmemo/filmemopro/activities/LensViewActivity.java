package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentLensViewBinding;
import me.filmemo.filmemopro.model.LensViewModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @deprecated
 */
@Deprecated
public class LensViewActivity extends SecondaryDrawerActivity {

    private LensViewModel viewModel;
    private String lensId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        ActivityLensViewBinding binding = DataBindingUtil
//                .setContentView(this, R.layout.activity_lens_view);
//        setContentView(binding.getRoot());
//        binding.setLifecycleOwner(this);
//        setupToolbar(findViewById(R.id.toolbar));

        ContentLensViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_lens_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        viewModel = new ViewModelProvider(this).get(LensViewModel.class);
        lensId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        viewModel.init(lensId);
        viewModel.getLiveLens().observe(this, lens -> {
            if(lens != null) {
                viewModel.setFocalVisible(1, !StringUtil.isBlank(lens.getFocus1()));
                viewModel.setFocalVisible(2, !StringUtil.isBlank(lens.getFocus2()));
            }
        });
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
        if (id == R.id.edit && !StringUtil.isBlank(lensId)) {
            Intent intent = new Intent(this, EditLensActivity.class);
            intent.putExtra(StdExtras.EXTRA_ID, lensId);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
