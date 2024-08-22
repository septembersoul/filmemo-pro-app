package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import me.filmemo.filmemopro.R;

public class AboutApp extends BaseActivity {

    private final static String EMAIL = "septembersoul@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_app);
        setupToolbar(findViewById(R.id.toolbar));

        TextView versionText = findViewById(R.id.textVersion);
        String v = getResources().getString(R.string.app_name).toUpperCase();
        try {
            PackageInfo pInfo = getApplication().getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;

            v += " v" + version;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        versionText.setText(v);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> sendEmail());
    }

    private void sendEmail() {
        String[] addresses = {EMAIL};
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
//        intent.setData(Uri.parse("mailto:"));
//        intent.setType("*/*");
//        intent.setType("message/rfc822");
        intent.putExtra(Intent.EXTRA_EMAIL, addresses);
        intent.putExtra(Intent.EXTRA_SUBJECT, "FilmemoPRO App");

        try {
            startActivity(Intent.createChooser(intent, getResources().getString(R.string.chooser_email_to_devel)));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(AboutApp.this, getResources().getString(R.string.error_no_matching_apps), Toast.LENGTH_SHORT)
                    .show();
        }

    }

}
