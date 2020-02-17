package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 2019-01-11.
 */

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.HasTitle;
import me.filmemo.filmemopro.db.Lens;

/**
 * @author OneDX LLC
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
