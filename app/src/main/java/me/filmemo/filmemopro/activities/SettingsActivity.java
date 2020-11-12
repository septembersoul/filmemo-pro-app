package me.filmemo.filmemopro.activities;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceFragmentCompat;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.PreferencesConstants;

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
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);
        }

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            updateTimeInput(findPreference(PreferencesConstants.KEY_FIX_TIME));
            updateTimeInput(findPreference(PreferencesConstants.KEY_WASH_TIME));
            updateTimeInput(findPreference(PreferencesConstants.KEY_RINSE_TIME));
            updateTimeInput(findPreference(PreferencesConstants.KEY_AGITATION_FURTHER));
            updateTimeInput(findPreference(PreferencesConstants.KEY_AGITATION_REPEAT));
            updateTimeInput(findPreference(PreferencesConstants.KEY_AGITATION_START));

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