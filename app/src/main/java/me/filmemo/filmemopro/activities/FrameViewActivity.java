package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentFrameViewBinding;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.model.FrameViewModel;
import me.filmemo.filmemopro.util.StringUtil;

public class FrameViewActivity extends SecondaryDrawerActivity {

    private FrameViewModel viewModel;
    private String frameId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        ActivityFrameViewBinding binding = DataBindingUtil.setContentView(this, R.layout.activity_frame_view);
//        binding.setLifecycleOwner(this);
//        setContentView(binding.getRoot());
//        setupToolbar(findViewById(R.id.toolbar));

        ContentFrameViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_frame_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        viewModel = new ViewModelProvider(this).get(FrameViewModel.class);
        binding.setModel(viewModel);
        frameId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        if (!StringUtil.isBlank(frameId)) {
            viewModel.init(frameId);
            viewModel.getLiveFrame().observe(this, frame -> viewModel.onFrameLoaded());
        }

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
        Frame frame = viewModel.getLiveFrame().getValue();
        if (id == R.id.edit && frame != null) {
            Intent intent = new Intent(this, EditFramesActivity.class);
            intent.putExtra(EditFramesActivity.EXTRA_FILM_ID, frame.getFilmId());
            intent.putExtra(EditFramesActivity.EXTRA_CURRENT_FRAME, frame.getNumber() - 1);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
