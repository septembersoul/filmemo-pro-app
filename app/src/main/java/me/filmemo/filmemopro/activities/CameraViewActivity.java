package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.NameDescViewFragment;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.model.CameraModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Shows details for selected camera.<br/>
 * Accepts camera ID as string extra.
 *
 * @see StdExtras
 */
@Deprecated
public class CameraViewActivity extends SecondaryDrawerActivity {

    private String cameraId;
    private CameraModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_camera_view);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_camera_view, getContentFrame());

        cameraId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        model = new ViewModelProvider(this).get(CameraModel.class);
        model.init(cameraId);
        model.getCamera().observe(this, this::updateFragment);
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
        if (id == R.id.edit && !StringUtil.isBlank(cameraId)) {
            Intent intent = new Intent(CameraViewActivity.this, EditCameraActivity.class);
            intent.putExtra(StdExtras.EXTRA_ID, cameraId);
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

    private void updateFragment(Camera camera) {
        FragmentManager fm = getSupportFragmentManager();
        NameDescViewFragment fragment = (NameDescViewFragment) fm.findFragmentById(R.id.nameDescFragment);
        if(camera != null) {
            if(!StringUtil.isBlank(camera.getTitle()))
                fragment.setTitleValue(camera.getTitle());
            if(!StringUtil.isBlank(camera.getDescription()))
                fragment.setDescriptionValue(camera.getDescription());
        }
    }

}
