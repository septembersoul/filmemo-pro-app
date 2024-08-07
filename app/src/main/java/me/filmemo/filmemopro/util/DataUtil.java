package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 2019-01-11.
 */

import android.content.res.Resources;
import android.text.TextUtils;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.HasTitle;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.Lens;

/**
 *
 */
public class DataUtil {

    public static List<String> collectTitles(List<? extends HasTitle> items) {
        List<String> list = new ArrayList<>();
        if(items != null) {
            for (HasTitle c : items) {
                list.add(c.getTitle());
            }
        }
        return list;
    }

    public static Optional<Lens> findLensByTitle(List<Lens> lenses, String title) {
        Lens lens = null;
        if(!StringUtil.isBlank(title) && lenses != null) {
            for (Lens l : lenses) {
                if (l != null && title.equals(l.getTitle())) lens = l;
            }
        }
        return Optional.ofNullable(lens);
    }

    /**
     * Translates chemistry type to i18n string.
     * @param machineType Chemistry type
     * @param resources   Resources object
     * @return  i18n string
     */
    public static String chemistryTypeToTranslatedString(String machineType, Resources resources) {
        switch (machineType) {
            case Chemistry.TYPE_DEVELOPER:
                return resources.getString(R.string.type_developer);
            case Chemistry.TYPE_FIXER:
                return resources.getString(R.string.type_fixer);
            case Chemistry.TYPE_STOP_BATH:
                return resources.getString(R.string.type_stop_bath);
        }
        return "";
    }

    public static String chemistryTranslatedStringToType(String i18nString, Resources resources) {
        if (resources.getString(R.string.type_developer).equals(i18nString)) {
            return Chemistry.TYPE_DEVELOPER;
        } else if (resources.getString(R.string.type_fixer).equals(i18nString)) {
            return Chemistry.TYPE_FIXER;
        } else if (resources.getString(R.string.type_stop_bath).equals(i18nString)) {
            return Chemistry.TYPE_STOP_BATH;
        }
        return "";
    }

    /**
     * Returns list of available chemistry types (for DB storage).
     * @return List of strings
     */
    public static List<String> chemistryTypes() {
        return Arrays.asList(
                Chemistry.TYPE_DEVELOPER,
                Chemistry.TYPE_FIXER,
                Chemistry.TYPE_STOP_BATH
        );
    }

    /**
     * Returns list of translated chemistry types.
     * @param resources Resources
     * @return List of strings
     */
    public static List<String> chemistryTypeStrings(Resources resources) {
        List<String> translated = new ArrayList<>();
        for (String type: chemistryTypes()) {
            translated.add(chemistryTypeToTranslatedString(type, resources));
        }
        return translated;
    }

    /**
     * String representation of fixing time (A+B).
     *
     * @param developmentInfo Film development data
     * @return String representation of fixing time
     */
    public static String fixingTimeString(DevelopmentInfo developmentInfo) {
        List<String> vals = new ArrayList<>();
        if(developmentInfo != null) {
            if (!StringUtil.isBlank(developmentInfo.getFixTimeA())) {
                vals.add(developmentInfo.getFixTimeA());
            }
            if (!StringUtil.isBlank(developmentInfo.getFixTimeB())) {
                vals.add(developmentInfo.getFixTimeB());
            }
        }
        return TextUtils.join(" + ", vals);
    }

    public static String agitationSchemeString(DevelopmentInfo developmentInfo) {
        List<String> vals = new ArrayList<>();
        if(developmentInfo != null) {
            if (!StringUtil.isBlank(developmentInfo.getAgitationStart())) {
                vals.add(developmentInfo.getAgitationStart());
            }
            if (!StringUtil.isBlank(developmentInfo.getAgitationFurther())) {
                vals.add(developmentInfo.getAgitationFurther());
            }
            if (!StringUtil.isBlank(developmentInfo.getAgitationRepeat())) {
                vals.add(developmentInfo.getAgitationRepeat());
            }
        }
        return TextUtils.join(" / ", vals);
    }

    public static int getSelectedIndexFromAdapter(ArrayAdapter<CharSequence> adapter, CharSequence value) {
        int position = 0;
        if(adapter != null && !StringUtil.isBlank(value)) {
            position = adapter.getPosition(value);
            if(position < 0 ) position = 0;
        }
        return position;
    }

    public static String getSelectedValueFromAdapter(ArrayAdapter<CharSequence> adapter, int index) {
        if(adapter != null) {
            return (String) adapter.getItem(index);
        }
        return "";
    }

    /**
     * Retrieves string value from {@link LiveData}
     * or returns empty string if it has no value.
     *
     * @param liveData Live data
     * @return String value or empty string
     */
    public static String getStringOrEmpty(@NonNull LiveData<String> liveData) {
        if (liveData.getValue() == null)
            return "";
        return liveData.getValue();
    }

//    public static List<String> collectSavedCameras(List<Frame> frames) {
//        List<String> collected = new ArrayList<>();
//        if (frames != null) {
//            for (Frame f : frames) {
//                String camera = f.getCamera();
//                if (!StringUtils.isBlank(camera) && !collected.contains(camera)) {
//                    collected.add(camera);
//                }
//            }
//        }
//        return collected;
//    }
//
//    public static List<String> collectSavedLenses(List<Frame> frames) {
//        List<String> collected = new ArrayList<>();
//        if (frames != null) {
//            for (Frame f : frames) {
//                String lens = f.getLens();
//                if (!StringUtils.isBlank(lens) && !collected.contains(lens)) {
//                    collected.add(lens);
//                }
//            }
//        }
//        return collected;
//    }

}
