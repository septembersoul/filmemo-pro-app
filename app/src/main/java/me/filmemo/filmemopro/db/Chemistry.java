package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2020-02-18.
 */

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

import me.filmemo.filmemopro.HasTitle;

@Entity(tableName = "chemistry",
        indices = {
                @Index(name = "brand_type", value = {"brand", "type"}),

        })
public class Chemistry implements Serializable, HasTitle {

    public static final String TYPE_DEVELOPER = "developer";
    public static final String TYPE_FIXER = "fixer";
    public static final String TYPE_STOP_BATH = "stop";

    @PrimaryKey
    @NonNull
    private String id = "";
    /**
     * Brand name (Kodak XTOL, Ilford ID11 etc.)
     */
    private String brand = "";
    /**
     * Chemistry type (developer, fixer etc)
     */
    private String type = "";
    /**
     * Notes
     */
    private String notes = "";

    public Chemistry() {
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Ignore
    @Override
    public String getTitle() {
        return brand;
    }
}
