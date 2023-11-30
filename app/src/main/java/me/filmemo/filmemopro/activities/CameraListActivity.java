package me.filmemo.filmemopro.activities;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.CameraEditSheetFragment;
import me.filmemo.filmemopro.activities.fragments.CameraViewSheetFragment;
import me.filmemo.filmemopro.activities.fragments.FilterViewSheetFragment;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.model.CameraListViewModel;
import me.filmemo.filmemopro.view.CameraListRecyclerAdapter;

/**
 * Shows full camera list
 */
public class CameraListActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private CameraListRecyclerAdapter recyclerViewAdapter;
    private CameraListViewModel viewModel;
    private ImageView background;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getLayoutInflater().inflate(R.layout.content_camera_list, getContentFrame());

        background = findViewById(R.id.background);

        getFab().setOnClickListener(view -> showEditCameraDialog(""));
        getFab().show();

        recyclerView = findViewById(R.id.cameraList);
        recyclerViewAdapter = new CameraListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(CameraListViewModel.class);
        viewModel.getCameraList().observe(CameraListActivity.this, cameras -> {
            recyclerViewAdapter.setItems(cameras);
            toggleContentView(!cameras.isEmpty());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_cameras);
    }

//    /**
//     * Dispatch incoming result to the correct fragment.
//     *
//     * @param requestCode
//     * @param resultCode
//     * @param data
//     */
//    @Deprecated
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == RESULT_OK) {
//            Toast.makeText(
//                    getApplicationContext(),
//                    R.string.mess_data_saved,
//                    Toast.LENGTH_LONG).show();
//        }
//    }

    /**
     * Called when a view has been clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        Camera camera = (Camera) v.getTag();
        showViewCameraDialog(camera.getId());
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    private void confirmAndRemove(Camera camera) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_remove_camera))
                .setMessage("")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                    viewModel.deleteCamera(camera);
                })
                .setNegativeButton(android.R.string.no, null).show();
    }

    public void showPopup(View v) {
        Camera tag = (Camera) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                showViewCameraDialog(tag.getId());
                return true;
            } else if (itemId == R.id.edit) {
                showEditCameraDialog(tag.getId());
                return true;
            } else if (itemId == R.id.remove) {
                confirmAndRemove(tag);
                return true;
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_edit_list_item, popup.getMenu());
        popup.show();
    }

    private void showViewCameraDialog(@NonNull String id) {
        var fr = new CameraViewSheetFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FilterViewSheetFragment.ARG_ID, id);
        fr.setArguments(bundle);
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

    private void showEditCameraDialog(@NonNull String cameraId) {
        CameraEditSheetFragment fr = new CameraEditSheetFragment();
        fr.setResultListener( result -> {
            if (result)
                Toast.makeText(
                        getApplicationContext(),
                        R.string.mess_data_saved,
                        Toast.LENGTH_SHORT).show();
        });
        Bundle bundle = new Bundle();
        bundle.putString(CameraEditSheetFragment.ARG_CAMERA_ID, cameraId);
        fr.setArguments(bundle);
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

}
