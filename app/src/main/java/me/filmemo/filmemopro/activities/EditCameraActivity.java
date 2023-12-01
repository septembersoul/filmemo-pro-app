package me.filmemo.filmemopro.activities;

import android.os.Bundle;

import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.NameDescFormFragment;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.model.CameraModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Camera editor.<br/>
 * Accepts camera ID as string extra.
 *
 * @see StdExtras
 * @deprecated
 */
public class EditCameraActivity extends SecondaryDrawerActivity implements NameDescFormFragment.OnFormSubmitListener {

    private static final String TAG = "EditCameraActivity";
    private NameDescFormFragment fragment;
    private CameraModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_edit_camera);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_edit_camera, getContentFrame());

        FragmentManager fm = getSupportFragmentManager();
        fragment = (NameDescFormFragment) fm.findFragmentById(R.id.nameDescFragment);

        String cameraId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        if (!StringUtil.isBlank(cameraId)) {
            setTitle(R.string.edit_camera);
        } else {
            setTitle(R.string.add_camera);
        }
        model = new ViewModelProvider(this).get(CameraModel.class);
        model.init(cameraId);
        model.getCamera().observe(this, camera -> {
            if(camera != null) {
                fragment.setTitleValue(camera.getTitle());
                fragment.setDescriptionValue(camera.getDescription());
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        updateCamera();
    }

    @Override
    public void onFormSubmit(String title, String description) {
        updateCamera();
        model.saveCamera(new DefaultDataSaveTaskListener(getApplicationContext()));
        setResult(RESULT_OK);
        finish();
    }

    private void updateCamera() {
        Camera c = model.getCamera().getValue();
        if(c != null) {
            c.setTitle(fragment.getTitleValue());
            c.setDescription(fragment.getDescriptionValue());
        }
    }

}
