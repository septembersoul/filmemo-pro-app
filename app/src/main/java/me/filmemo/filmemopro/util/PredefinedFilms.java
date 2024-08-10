package me.filmemo.filmemopro.util;

import android.content.res.Resources;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import me.filmemo.filmemopro.R;

/**
 * @author Taras Kortunov 2019-08-15
 */
public class PredefinedFilms {

    private static PredefinedFilms INSTANCE;

    private static final Gson gson = new Gson();
    private final Map<String, List<PredefinedFilmItem>> lib;
    private List<String> brands = new ArrayList<>();

    private PredefinedFilms(Map<String, List<PredefinedFilmItem>> lib) {
        this.lib = lib;
    }

    public static PredefinedFilms getInstance(Resources resources) {
        Map<String, List<PredefinedFilmItem>> lib = null;
        if(INSTANCE == null) {
            try {
                String json = StringUtil.inputStreamToString(resources.openRawResource(R.raw.film_brands));
                Type type = new TypeToken<Map<String, List<PredefinedFilmItem>>>() {}.getType();
                lib = gson.fromJson(json, type);
            } catch (IOException ex) {
                Log.e("PredefinedFilms", "Failed to load JSON resource", ex);
            }
            INSTANCE = new PredefinedFilms(lib);
            INSTANCE.extractBrands();
        }
        return INSTANCE;
    }

    public List<String> brands() {
        return brands;
    }

    public List<PredefinedFilmItem> filmsForBrand(String brand) {
        return lib.get(brand);
    }

    public List<String> filmNamesForBrand(String brand) {
        List<String> names = new ArrayList<>();
        List<PredefinedFilmItem> films = lib.get(brand);
        if (films != null) {
            for(PredefinedFilmItem item : films) {
                names.add(item.getName());
            }
        }
        return names;
    }

    private void extractBrands() {
        if(lib != null) {
            List<String> brands = new ArrayList<>(lib.keySet());
            Collections.sort(brands);
            this.brands = brands;
        }
    }

}
