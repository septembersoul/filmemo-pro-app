package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-05-15.
 */

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Objects;

import me.filmemo.filmemopro.HasTitle;

/**
 * DB entry for cameras.
 *
 * @author The New Medical Product Server LLC
 */
@Entity(tableName = "cameras", indices = @Index("title"))
public class Camera implements HasTitle, Serializable {

    @PrimaryKey @NonNull
    private String id = "";

    private String title = "";

    private String description = "";

    public Camera() {
    }

//    public Camera(String title, String description) {
//        this.title = title;
//        this.description = description;
//    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = Objects.requireNonNull(id);
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description != null)
            this.description = description.trim();
    }
}
