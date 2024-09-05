package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-09-09.
 */

import static androidx.room.ForeignKey.CASCADE;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * Represents single film frame.
 *
 * @author OneDX LLC
 */
@Entity(tableName = "frames",
        indices = {
                @Index("camera"),
                @Index(name="filmId", value = "filmId")
        },
        foreignKeys = @ForeignKey(entity = FilmRoll.class,
                parentColumns = "id",
                childColumns = "filmId",
                onDelete = CASCADE)
)
public class Frame implements Serializable {

    public static final String FILTER_DELIMITER = "~$~";
    public static final String FILTER_DELIMITER_REGEX = "\\~\\$\\~";

    @PrimaryKey @NonNull
    private String id = "";

    private String filmId = "";
    /**
     * Frame number.
     * 1, 2, 3 ... 54
     */
    private int number = 1;
    /**
     * Applied filter list.
     */
    private String filters = "";
    /**
     * Used lens name
     */
    private String lens = "";
    /**
     * Used camera name
     */
    private String camera = "";
    /**
     * Used shutter speed (example: 1/30, 1/250, 8")
     */
    private String shutterSpeed = "";
    /**
     * Used aperture
     */
    private String aperture = "";
    /**
     * Used focus length
     */
    private String focus = "";
    /**
     * Additional notes
     */
    private String notes = "";
    /**
     * GPS coordinates
     */
    private String gps = "";
    /**
     * Filepath for preview image
     */
    private String preview = "";
    /**
     * Creation timestamp (ms)
     */
    private long created = 0;
    /**
     * Time zone ID which was used by device at creation time.
     */
    private String timeZoneId = "UTC";

    public Frame(){}

    /**
     * Copy constructor. Ignores <code>id</code> and <code>preview</code> fields.
     *
     * @param frame Original frame
     */
    public Frame(Frame frame) {
        this();
        this.aperture = frame.aperture;
        this.camera = frame.camera;
        this.created = frame.created;
        this.filmId = frame.filmId;
        this.filters = frame.filters;
        this.focus = frame.focus;
        this.gps = frame.gps;
        this.lens = frame.lens;
        this.notes = frame.notes;
        this.number = frame.number;
        this.shutterSpeed = frame.shutterSpeed;
        this.timeZoneId = frame.timeZoneId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFilmId() {
        return filmId;
    }

    public void setFilmId(String filmId) {
        this.filmId = filmId;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public String getLens() {
        return lens;
    }

    public void setLens(String lens) {
        this.lens = lens;
    }

    public String getCamera() {
        return camera;
    }

    public void setCamera(String camera) {
        this.camera = camera;
    }

    public String getShutterSpeed() {
        return shutterSpeed;
    }

    public void setShutterSpeed(String shutterSpeed) {
        this.shutterSpeed = shutterSpeed.trim();
    }

    public String getAperture() {
        return aperture;
    }

    public void setAperture(String aperture) {
        this.aperture = aperture.trim();
    }

    public String getFocus() {
        return focus;
    }

    public void setFocus(String focus) {
        this.focus = focus.trim();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes.trim();
    }

    public String getGps() {
        return gps;
    }

    public void setGps(String gps) {
        this.gps = gps;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public String getTimeZoneId() {
        return timeZoneId;
    }

    public void setTimeZoneId(String timeZoneId) {
        this.timeZoneId = timeZoneId;
    }
}
