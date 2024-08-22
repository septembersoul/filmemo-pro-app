package me.filmemo.filmemopro.activities;
/*
 * Created by Taras Kortunov on 2019-02-03.
 */

import android.content.DialogInterface;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.exception.UndefinedStorageDirException;
import me.filmemo.filmemopro.util.StorageManager;

/**
 * @author OneDX LLC
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected static int STATUS_SUCCESS = 0;
    protected static int STATUS_ERROR = 1;

    private StorageManager storageManager;
    private StoragePickedCallback currentStoragePickedCallback = null;
    private ActivityResultLauncher<Uri> launcher;

    void setupToolbar(Toolbar toolbar) {
        setSupportActionBar(toolbar);
        ActionBar supportActionBar = getSupportActionBar();
        if(supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        storageManager = new StorageManager(getApplicationContext());
        launcher = registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(),
                uri -> {
                    if (uri != null) {
                        storageManager.saveRootDir(uri);
                        if (currentStoragePickedCallback != null)
                            currentStoragePickedCallback.call();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        launcher.unregister();
    }

    protected void testAndPickStorageDir(final StoragePickedCallback callback) {
        try {
            storageManager.getBackupDir();
            if (callback != null)
                callback.call();
        } catch (UndefinedStorageDirException ex) {
            showStorageWarnDialog( (dialog, button) -> {
                currentStoragePickedCallback = callback;
                launcher.launch(null);
            } );
        } catch (StorageException ex) {
            Toast.makeText(this, getResources()
                            .getString(R.string.mess_data_save_error) + ": " + ex.getLocalizedMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

//    protected abstract void onStoragePicked();

    public StorageManager getStorageManager() {
        return storageManager;
    }

//    protected void overridePendingTransitionEnter() {
//        overridePendingTransition(R.anim.slide_from_right, R.anim.slide_to_left);
//    }
//
//    protected void overridePendingTransitionExit() {
//        overridePendingTransition(R.anim.slide_from_left, R.anim.slide_to_right);
//    }

    protected void showStatusMessage(String message, int status) {
        Resources resources = getResources();
        MaterialAlertDialogBuilder builder;
        if(status == STATUS_ERROR) {
            builder = new MaterialAlertDialogBuilder(this)
                    .setIcon(R.drawable.mat_warning_24dp);
        } else {
            builder = new MaterialAlertDialogBuilder(this, R.style.CustomMaterialInfoDialog)
                    .setIcon(R.drawable.mat_info_24dp);
        }
        builder.setTitle(resources.getString(R.string.dlg_error))
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    protected void showStorageWarnDialog(final DialogInterface.OnClickListener okListener) {
        Resources resources = getResources();
        //todo Set up correct message strings
        new MaterialAlertDialogBuilder(this, R.style.CustomMaterialInfoDialog)
                .setTitle(resources.getString(R.string.error_storage_dir_undefined))
                .setMessage("You will be prompted to select a folder to store application data.")
                .setIcon(R.drawable.mat_info_24dp)
                .setPositiveButton(android.R.string.ok, okListener).show();
                //.setNegativeButton(android.R.string.no, null).show();
    }

    public abstract static class StoragePickedCallback {
        public abstract void call();
    }

}
