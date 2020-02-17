package me.filmemo.filmemopro.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.TimeZone;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.FrameEditForm;
import me.filmemo.filmemopro.activities.fragments.ShutterLongDialogFragment;
import me.filmemo.filmemopro.activities.fragments.ShutterShortDialogFragment;
import me.filmemo.filmemopro.db.DbResult;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.PrimaryKeyGenerator;
import me.filmemo.filmemopro.model.FrameListViewModel;
import me.filmemo.filmemopro.model.IViewModelListener;
import me.filmemo.filmemopro.util.StringUtil;

public class EditFramesActivity extends BaseActivity
        implements IViewModelListener<DbResult>,
        ShutterShortDialogFragment.ShutterShortDialogListener,
        ShutterLongDialogFragment.ShutterLongDialogListener
{

    /**
     * This frame index must be specified if user adds new frame to
     * existent non-empty film.
     */
    static final int INDEX_CONTINUE_SHOOTING = 99999;
    static final String DEFAULT_APERTURE = "5.6";
    private static final float FAB_ALPHA = 0.6f;

    private static String EXTRA_PREFIX = "me.filmemo.filmemopro.activities.EditFramesActivity";
    static final String EXTRA_CURRENT_FRAME = EXTRA_PREFIX+".currentFrame";
    static final String EXTRA_FILM_ID = EXTRA_PREFIX+".filmId";
    static final String EXTRA_DEFAULT_CAMERA = EXTRA_PREFIX+".defCamera";

    private static final String STATE_KEY_INIT_FRAME_OPENED = "initFrameWasOpened";
    private static final String STATE_KEY_CURRENT_FRAME = "currentFrame";
    private static final String STATE_KEY_CURRENT_INDEX = "currentFrameIndex";

    private FloatingActionButton saveFab;
    private FloatingActionButton nextFrameFab;
    private FloatingActionButton prevFrameFab;

    private FrameEditForm fragment;
    private FrameListViewModel frameListModel;
    private String filmId = "";
    private String defaultCamera;
    private Frame currentFrame;
    private List<Frame> frames;
    /**
     * Current frame index (starts from 0)
     */
    private int currentFrameIndex;
    private boolean initFrameWasOpened = false;

    @Override
    public void onWorkStarted() {
//        waitDialogFragment.show(getSupportFragmentManager(), "WaitDialog");
    }

    @Override
    public void onWorkFinished(DbResult result) {
        if(result.getStatus() == DbResult.STATUS_SUCCESS) {
            fragment.startColorAnimation(false);
        } else {
            fragment.startColorAnimation(true);
            Toast.makeText(
                    getApplicationContext(),
                    R.string.mess_data_save_error,
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(savedInstanceState != null) {
            initFrameWasOpened = savedInstanceState.getBoolean(STATE_KEY_INIT_FRAME_OPENED);
            currentFrame = (Frame) savedInstanceState.getSerializable(STATE_KEY_CURRENT_FRAME);
            currentFrameIndex = savedInstanceState.getInt(STATE_KEY_CURRENT_INDEX);
        } else {
            currentFrameIndex = getIntent().getIntExtra(EXTRA_CURRENT_FRAME, 0);
        }

        setContentView(R.layout.activity_edit_frames);
        setupToolbar(findViewById(R.id.toolbar));

        filmId = getIntent().getStringExtra(EXTRA_FILM_ID);
        if(StringUtil.isBlank(filmId)) {
            showStatusMessage("Film not found", STATUS_ERROR);
        }
        defaultCamera = getIntent().getStringExtra(EXTRA_DEFAULT_CAMERA);

        FragmentManager fm = getSupportFragmentManager();
        fragment = (FrameEditForm) fm.findFragmentById(R.id.fragmentFrameEditForm);

        saveFab = findViewById(R.id.fabSave);
//        saveFab.setAlpha(FAB_ALPHA);
        saveFab.setOnClickListener(view -> saveFrame());

        nextFrameFab = findViewById(R.id.nextFrame);
//        nextFrameFab.setAlpha(FAB_ALPHA);
        nextFrameFab.setOnClickListener(view -> switchToNextExistentFrame());

        prevFrameFab = findViewById(R.id.prevFrame);
//        prevFrameFab.setAlpha(FAB_ALPHA);
        prevFrameFab.setOnClickListener(view -> switchToPrevExistentFrame());

//        frameListModel = ViewModelProviders.of(this).get(FrameListViewModel.class);
        frameListModel = new ViewModelProvider(this).get(FrameListViewModel.class);
        frameListModel.init(filmId);
        frameListModel.setModelListener(this);
        frameListModel.getFrames().observe(EditFramesActivity.this, frames -> {
            this.frames = frames;
            updateFabVisibility();
            if(frames == null || frames.size() == 0) {
                startFreshFilm();
            }
            else if(currentFrameIndex == INDEX_CONTINUE_SHOOTING) {
                continueShooting();
            }
            else if (!initFrameWasOpened) {
                showCurrentIndex();
            } else {
                updateActionBar();
            }
        });
    }

    @Override
    public void onShutterSelected(ShutterShortDialogFragment dialog) {
        fragment.setShutterSpeed(dialog.selectedShutterSpeed());
    }

    @Override
    public void onShutterSelected(ShutterLongDialogFragment dialog) {
        fragment.setShutterSpeed(dialog.selectedShutterSpeed());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_KEY_INIT_FRAME_OPENED, initFrameWasOpened);
        outState.putSerializable(STATE_KEY_CURRENT_FRAME, currentFrame);
        outState.putInt(STATE_KEY_CURRENT_INDEX, currentFrameIndex);
    }

    private void startFreshFilm() {
        initFrameWasOpened = true;
        currentFrameIndex = 0;
        // currentFrame could be restored from saved state
        if(currentFrame == null) {
            currentFrame = createNewFrame();
        }
        updateEditForm();
        updateFabVisibility();
    }

    private void continueShooting() {
        initFrameWasOpened = true;
        currentFrameIndex = frames.size();
        Frame previousFrame = frames.get(currentFrameIndex - 1);
        if(previousFrame != null) {
            defaultCamera = previousFrame.getCamera();
            // Assign previous frame as current. It will be cloned on the following step
            currentFrame = previousFrame;
        }
        currentFrame = createNewFrame();
        updateEditForm();
        updateFabVisibility();
    }

    /**
     * Creates new frame object.
     *
     * @return If film does not contain any frames, returns new empty frame.
     * Otherwise, returns clone of current frame.
     */
    private Frame createNewFrame() {
        Frame frame = currentFrame == null ? new Frame() : new Frame(currentFrame);
        frame.setNumber(currentFrameIndex + 1);
        frame.setFilmId(filmId);
        if(StringUtil.isBlank(frame.getAperture())) {
            frame.setAperture(DEFAULT_APERTURE);
        }
        if(StringUtil.isBlank(frame.getCamera())) frame.setCamera(defaultCamera);
        frame.setNotes("");
        frame.setCreated(System.currentTimeMillis());
        frame.setTimeZoneId(TimeZone.getDefault().getID());
        return frame;
    }

    private void switchToNextExistentFrame() {
        if(frames.size() > currentFrameIndex+1) {
            currentFrameIndex++;
            currentFrame = frames.get(currentFrameIndex);
            updateFabVisibility();
            updateEditForm();
        }
    }

    private void switchToPrevExistentFrame() {
        if(currentFrameIndex > 0) {
            currentFrameIndex--;
            currentFrame = frames.get(currentFrameIndex);
            updateFabVisibility();
            updateEditForm();
        }
    }

    /**
     * Loads frame from current index.
     * If current index is out of range, loads first frame.
     */
    private void showCurrentIndex() {
        initFrameWasOpened = true;
        if(currentFrameIndex >= 0 && currentFrameIndex < frames.size()) {
            currentFrame = frames.get(currentFrameIndex);
        } else {
            currentFrame = frames.get(0);
        }
        updateFabVisibility();
        updateEditForm();
    }

    private void saveFrame() {
        if(currentFrame != null) {
            if(fragment.validateFields()) {
                if (StringUtil.isBlank(currentFrame.getId())) {
                    currentFrame.setId(PrimaryKeyGenerator.nextKey());
//                    currentFrame.setCreated(System.currentTimeMillis());
                    frameListModel.add(currentFrame);
                } else {
                    frameListModel.update(currentFrame);
                }
                if (frames.size() > currentFrameIndex + 1) {
                    switchToNextExistentFrame();
                } else {
                    currentFrameIndex++;
                    currentFrame = createNewFrame();
                    updateEditForm();
                }
            }
        } else {
            showStatusMessage(getResources().getString(R.string.dlg_frame_undefined), STATUS_ERROR);
        }
    }

    private void updateEditForm() {
        fragment.setFrame(currentFrame);
        updateActionBar();
    }

    private void updateActionBar() {
        ActionBar supportActionBar = getSupportActionBar();
        if(supportActionBar != null && currentFrame != null) {
            supportActionBar.setTitle(
                    getResources().getString(R.string.edit_frame) + " [" + currentFrame.getNumber() + "]"
            );
        }
    }

    private void updateFabVisibility() {
        if(frames == null || frames.isEmpty()) {
            prevFrameFab.hide();
            nextFrameFab.hide();
        } else {
            if (currentFrameIndex <= 0) {
                prevFrameFab.hide();
            } else {
                prevFrameFab.show();
//                prevFrameFab.setAlpha(FAB_ALPHA);
            }
            if (frames.size() <= currentFrameIndex + 1) {
                nextFrameFab.hide();
            } else {
                nextFrameFab.show();
//                nextFrameFab.setAlpha(FAB_ALPHA);
            }
        }
    }

}
