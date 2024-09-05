package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-07-21.
 */

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

import me.filmemo.filmemopro.HasTitle;

/**
 * DB entry for lenses
 * @author The New Medical Product Server LLC
 */
@Entity(tableName = "lenses", indices = @Index("title"))
public class Lens implements HasTitle, Serializable {

    @PrimaryKey @NonNull
    private String id = "";
    private String title = "";
    private String model = "";
    private String description = "";
    private int zoom;
    private String focus1 = "";
    private String focus2 = "";
    private String apt1 = "";
    private String apt2 = "";

    public Lens() { }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title.trim();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description.trim();
    }

    public int getZoom() {
        return zoom;
    }

    public void setZoom(int zoom) {
        this.zoom = zoom;
    }

    public String getFocus1() {
        return focus1;
    }

    public void setFocus1(String focus1) {
        this.focus1 = focus1.trim();
    }

    public String getFocus2() {
        return focus2;
    }

    public void setFocus2(String focus2) {
        this.focus2 = focus2.trim();
    }

    public String getApt1() {
        return apt1;
    }

    public void setApt1(String apt1) {
        this.apt1 = apt1.trim();
    }

    public String getApt2() {
        return apt2;
    }

    public void setApt2(String apt2) {
        this.apt2 = apt2.trim();
    }

//    @Ignore
//    public String formatTitle() {
//        return getName() + " " + formatFocus() + " " + formatAperture();
//    }

//    @Ignore
//    public String formatFocus() {
//        if(StringUtils.isBlank(getFocus2()) || getFocus1().equals(getFocus2())) {
//            return getFocus1() + "mm";
//        } else {
//            return getFocus1() + "-" + getFocus2() + "mm";
//        }
//    }
//
//    @Ignore
//    public String formatAperture() {
//        if(StringUtils.isBlank(getApt2()) || getApt1().equals(getApt2())) {
//            return "f/" + getApt1();
//        } else {
//            return "f/" + getApt1() + "-" + getApt2();
//        }
//    }

}
