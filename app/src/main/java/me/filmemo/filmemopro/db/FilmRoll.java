package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-05-15.
 */

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * Represents film roll
 */
@Entity(tableName = "film_rolls",
        indices = {
                @Index(value="camera"),
                @Index(value="created"),
                @Index(value="name"),
                @Index(value="state")
})
public class FilmRoll implements Serializable {

    @PrimaryKey @NonNull
    private String id = "";
    /**
     * Brand + name (Like: Ilford PANF+)
     */
    private String name = "";
    /**
     * Roll type: 120, 135, 220
     */
    private String type = "";
    /**
     * Nominal ISO
     */
    private String iso = "";
    /**
     * Used ISO (push/pull)
     */
    private String isoExposed = "";
    /**
     * Camera name
     */
    private String camera = "";
    /**
     * Description (model name, location etc.)
     */
    private String description = "";
    /**
     * Additional notes
     */
    private String notes = "";
    /**
     * Creation timestamp (milliseconds)
     */
    private long created;
    /**
     * Time zone ID which was used by device at creation time.
     */
    private String timeZoneId = "UTC";

    /**
     * 0 -> Active film
     * 1 -> Archived film
     */
    private int state = 0;

    public FilmRoll() { }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns film brand name.
     *
     * @return film brand name.
     */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name.trim();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type.trim();
    }

    public String getIso() {
        return iso;
    }

    public void setIso(String iso) {
        this.iso = iso.trim();
    }

    public String getIsoExposed() {
        return isoExposed;
    }

    public void setIsoExposed(String isoExposed) {
        this.isoExposed = isoExposed.trim();
    }

    public String getCamera() {
        return camera;
    }

    public void setCamera(String camera) {
        this.camera = camera;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes.trim();
    }

    /**
     *
     * @return Timestamp in milliseconds
     */
    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description.trim();
    }

    public String getTimeZoneId() {
        return timeZoneId;
    }

    public void setTimeZoneId(String timeZoneId) {
        this.timeZoneId = timeZoneId;
    }

    /**
     * Returns archive state.
     * @return archive state
     */
    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }
}
