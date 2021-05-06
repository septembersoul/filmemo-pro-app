package me.filmemo.filmemopro.activities;
/*
 * Created by Taras Kortunov on 09.02.2021.
 */

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import me.filmemo.filmemopro.R;

/**
 * @deprecated
 */
//removeme
public class SplashActivity extends AppCompatActivity {

//    private static final String BASE64_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA4AFHZXSg6Bfcb619QSYz313Bp6ocgg6AX4RimwLaODoOXMrNPcP3jtlq44ptiYveDM3t4W6Pz7+K5WIKO6txgg/9KwCrOAIvgpkIS/invuYe7dZb+p5qdasZ++45T1lyshNUTW1P2592y3YTxBC/yVMIcwi19BdNNF/PE0VqyY0eZC5E507Up/FuPhrcYl82qIDFHBGRlOWmPE/BEgYFx6K6moxA3lccejPogNnLMVdKM1ePb6MPbq1Xf4Nj19/PRGfD5qBrlN/0b6rk+mUQvW8KM62tbesZw+qdMxFBGKY5EYHLmOCWfiOe/bjsZQoWuwXeIh3tHoIS4+hLcJWaIQIDAQAB";
//    private static final byte[] SALT = new byte[] {
//            114, -12, 113, 84, -85, -12, -123, 61, 15, 56, 40, -67, -118, -93, -46, 115, -73, 78, 36
//    };
//
//    private LicenseCheckerCallback licenseCheckerCallback;
//    private LicenseChecker checker;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.content_splash_screen);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 1200);


//        licenseCheckerCallback = new LicCheckerCallback();
//        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
//        checker = new LicenseChecker(
//                this, new ServerManagedPolicy(this,
//                new AESObfuscator(SALT, getPackageName(), deviceId)),
//                BASE64_PUBLIC_KEY
//        );
//        checker.checkAccess(licenseCheckerCallback);
    }

//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        checker.onDestroy();
//    }

//    protected void showError(int reason) {
//        Resources resources = getResources();
//        new AlertDialog.Builder(this)
//                .setTitle(resources.getString(R.string.dlg_error))
//                .setMessage(reason == Policy.RETRY ? "Cannot validate your license" : "Buy this app")
//                .setIcon(android.R.drawable.ic_dialog_alert)
//                .setCancelable(false)
//                .setPositiveButton(R.string.retry, (dialog, which) -> {
//                    ////todo !!!!!!!!!!!!
//                    Uri marketUri = Uri.parse("market://details?id=me.filmemo.filmemopro");
//                    Intent marketIntent = new Intent(Intent.ACTION_VIEW, marketUri);
//                    startActivity(marketIntent);
//                    finish();
//                })
//                .show();
//    }

//    private class LicCheckerCallback implements LicenseCheckerCallback {
//        public void allow(int reason) {
//            if (isFinishing()) {
//                // Don't update UI if Activity is finishing.
//                return;
//            }
//            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
//            startActivity(intent);
//            finish();
//        }
//
//        public void dontAllow(int reason) {
//            if (isFinishing()) {
//                // Don't update UI if Activity is finishing.
//                return;
//            }
//
//            showError(reason);

//            if (reason == Policy.RETRY) {
//                // If the reason received from the policy is RETRY, it was probably
//                // due to a loss of connection with the service, so we should give the
//                // user a chance to retry. So show a dialog to retry.
//                showError();
//            } else {
//                // Otherwise, the user isn't licensed to use this app.
//                // Your response should always inform the user that the application
//                // isn't licensed, but your behavior at that point can vary. You might
//                // provide the user a limited access version of your app or you can
//                // take them to Google Play to purchase the app.
//                showDialog(DIALOG_GOTOMARKET);
//            }
//        }

//        private void displayResult(final String result) {
//            handler.post(new Runnable() {
//                public void run() {
//                    statusText.setText(result);
//                    setProgressBarIndeterminateVisibility(false);
//                    checkLicenseButton.setEnabled(true);
//                }
//            });
//        }

//        @Override
//        public void applicationError(int errorCode) {
//            dontAllow(Policy.NOT_LICENSED);
//        }
//    }

}
