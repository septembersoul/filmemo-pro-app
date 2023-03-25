package me.filmemo.filmemopro.activities;

import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceFragmentCompat;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.preferences.StorageDirectoryPreference;
import me.filmemo.filmemopro.util.StorageManager;

public class SettingsActivity extends SecondaryDrawerActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.content_frame, new SettingsFragment())
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_settings);
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {

        private StorageManager storageManager;
        private ActivityResultLauncher<Uri> storagePickerLauncher;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            storageManager = new StorageManager(getActivity().getApplicationContext());
            storagePickerLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(),
                    uri -> {
                        if(uri != null) {
                            storageManager.saveRootDir(uri);
                            Toast.makeText(
                                    getActivity().getApplicationContext(),
                                    R.string.mess_data_saved,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );
        }

        @NonNull
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_FIX_TIME)));
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_WASH_TIME)));
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_RINSE_TIME)));
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_AGITATION_FURTHER)));
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_AGITATION_REPEAT)));
            updateTimeInput(findPreference(getString(R.string.PREF_KEY_AGITATION_START)));

            StorageDirectoryPreference pref = findPreference(getString(R.string.PREF_KEY_STORAGE_PATH));
            if(pref != null) {
                pref.setOnClickListener(() -> {
                    storagePickerLauncher.launch(null);
                });
            }

            return super.onCreateView(inflater, container, savedInstanceState);
        }

        private void updateTimeInput(EditTextPreference numberPreference) {
            if (numberPreference != null) {
                numberPreference.setOnBindEditTextListener(
                        editText -> editText.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME));
            }
        }
    }
}