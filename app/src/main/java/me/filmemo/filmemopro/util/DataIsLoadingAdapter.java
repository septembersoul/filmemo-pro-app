package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 2019-01-18.
 */

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import java.util.Collections;

/**
 * @author OneDX LLC
 */
public class DataIsLoadingAdapter extends ArrayAdapter<String> {

    public static final String VAL_LOADING = "loading...";

    public DataIsLoadingAdapter(@NonNull Context context, int resource) {
        super(context, resource, Collections.singletonList(VAL_LOADING));
    }

}
