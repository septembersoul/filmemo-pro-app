package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 2019-01-11.
 */

import android.content.res.Resources;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.HasTitle;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Chemistry;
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

    public static String chemistryTypeString(String machineType, Resources resources) {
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
            translated.add(chemistryTypeString(type, resources));
        }
        return translated;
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
