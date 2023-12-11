package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.FrameViewSheetFragment;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.model.FrameListViewModel;
import me.filmemo.filmemopro.view.FrameListRecyclerAdapter;

public class FrameListActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private static final String EXTRA_PREFIX = "me.filmemo.filmemopro.activities.FrameListActivity";
    public static String EXTRA_FILM_ID = EXTRA_PREFIX + ".filmId";

    private FrameListRecyclerAdapter recyclerAdapter;
    private FrameListViewModel viewModel;
    private String filmId;
    private String defaultCamera = "";
    private ImageView background;
    private RecyclerView recyclerView;

    public void showPopup(View v) {
        Frame tag = (Frame) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                openFrame(tag);
                return true;
            } else if (itemId == R.id.edit) {
                editFrame(tag.getNumber() - 1);
                return true;
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_frame_list_item, popup.getMenu());
        popup.show();
    }

    @Override
    public void onClick(View v) {
        Frame tag = (Frame) v.getTag();
        if(tag != null) {
            openFrame(tag);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableBackActionArrow();

        getLayoutInflater().inflate(R.layout.content_frame_list, getContentFrame());
        background = findViewById(R.id.background);

        filmId = getIntent().getStringExtra(EXTRA_FILM_ID);

        getFab().setOnClickListener(view -> editFrame(EditFramesActivity.INDEX_CONTINUE_SHOOTING));
        getFab().show();

        recyclerView = findViewById(R.id.frameList);
        recyclerAdapter = new FrameListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerAdapter);

        viewModel = new ViewModelProvider(this).get(FrameListViewModel.class);
        viewModel.init(filmId);
        viewModel.getFrames().observe(this, frames -> {
            recyclerAdapter.setFrames(frames);
            toggleContentView(!frames.isEmpty());
        });
        viewModel.getFilm().observe(this, filmRoll -> {
            if(filmRoll != null) {
                defaultCamera = filmRoll.getCamera();
            }
        });
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    private void openFrame(Frame frame) {
//        Intent intent = new Intent(FrameListActivity.this, FrameViewActivity.class);
//        intent.putExtra(StdExtras.EXTRA_ID, frame.getId());
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivity(intent);
//        }
        var dialog = new FrameViewSheetFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(FrameViewSheetFragment.ARG_ID, frame.getId());
        dialog.setArguments(bundle);
        dialog.show(getSupportFragmentManager(), dialog.getTag());
    }

    private void editFrame(int frameIndex) {
        Intent intent = new Intent(FrameListActivity.this, EditFramesActivity.class);
        intent.putExtra(EditFramesActivity.EXTRA_FILM_ID, filmId);
        intent.putExtra(EditFramesActivity.EXTRA_CURRENT_FRAME, frameIndex);
        intent.putExtra(EditFramesActivity.EXTRA_DEFAULT_CAMERA, defaultCamera);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

}
