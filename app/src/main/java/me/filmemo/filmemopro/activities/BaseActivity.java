package me.filmemo.filmemopro.activities;
/*
 * Created by Taras Kortunov on 2019-02-03.
 */

import android.content.res.Resources;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import me.filmemo.filmemopro.R;

/**
 * @author OneDX LLC
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected static int STATUS_SUCCESS = 0;
    protected static int STATUS_ERROR = 1;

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

//    @Override
//    public void startActivity(Intent intent) {
//        super.startActivity(intent);
//        overridePendingTransitionEnter();
//    }
//
//    @Override
//    public void finish() {
//        super.finish();
//        overridePendingTransitionExit();
//    }

    protected void overridePendingTransitionEnter() {
        overridePendingTransition(R.anim.slide_from_right, R.anim.slide_to_left);
    }

    protected void overridePendingTransitionExit() {
        overridePendingTransition(R.anim.slide_from_left, R.anim.slide_to_right);
    }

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

}
