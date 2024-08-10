package me.filmemo.filmemopro.util;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * @author Taras Kortunov 2019-08-15
 */
public class PredefinedFilmItem implements Serializable {

    @SerializedName("name")
    private String name = "";
    @SerializedName("iso")
    private int iso = 0;

    public PredefinedFilmItem() {
    }

    public PredefinedFilmItem(String name, int iso) {
        this.name = name;
        this.iso = iso;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIso() {
        return iso;
    }

    public void setIso(int iso) {
        this.iso = iso;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
