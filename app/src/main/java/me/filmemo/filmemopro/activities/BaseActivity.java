package me.filmemo.filmemopro.activities;
/*
 * Created by Taras Kortunov on 2019-02-03.
 */

import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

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
            callback.call();
        } catch (UndefinedStorageDirException ex) {
            currentStoragePickedCallback = callback;
            launcher.launch(null);
        } catch (StorageException ex) {
            Toast.makeText(this, getResources()
                            .getString(R.string.mess_data_save_error) + ": " + ex.getMessage(),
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
        int icon;
        if(status == STATUS_ERROR) {
            icon = android.R.drawable.ic_dialog_alert;
        } else {
            icon = android.R.drawable.ic_dialog_info;
        }
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_error))
                .setMessage(message)
                .setIcon(icon)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    public abstract static class StoragePickedCallback {
        public abstract void call();
    }

}
