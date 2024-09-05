package me.filmemo.filmemopro.db;

import static androidx.room.ForeignKey.CASCADE;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Represents film development information.
 *
 */
@Entity(tableName = "film_development",
        indices = {
                @Index(value = "filmId"),
                @Index(value = "created"),
                @Index(value = "developer")
        },
        foreignKeys = @ForeignKey(entity = FilmRoll.class,
                parentColumns = "id",
                childColumns = "filmId",
                onDelete = CASCADE)
)
public class DevelopmentInfo {

    @PrimaryKey
    @NonNull
    private String id = "";
    /**
     * Foreign key to Films table
     */
    private String filmId = "";
    /**
     * ISO used for development
     */
    private String iso;
    /**
     * Developer brand
     */
    private String developer = "";
    /**
     * Developer dilution (1:1, 1:20 etc.).<br/>
     * Empty string for stock
     */
    private String dilution = "";
    /**
     * Development time
     */
    private String develTime = "";
    /**
     * Development temperature
     */
    private String develTemp;
    /**
     * Stop bath brand
     */
    private String stopBath = "";
    /**
     * Stop bath time
     */
    private String stopTime = "";
    /**
     * Fixer brand
     */
    private String fixer = "";
    /**
     * Fixing time
     */
    private String fixTimeA = "";
    /**
     * Fixing time
     */
    private String fixTimeB = "";
    /**
     * Time spent in hypo-clearer
     */
    private String fixRemovalTime = "";
    /**
     * Final wash time
     */
    private String finalWashTime = "";
    /**
     * Time spent in wetting agent (rinse aid)
     */
    private String rinseAidTime = "";
    /**
     * Agitation duration at the beginning
     */
    private String agitationStart = "";
    /**
     * Agitation duration on repeat
     */
    private String agitationFurther = "";
    /**
     * Agitation repeat time
     */
    private String agitationRepeat = "";
    /**
     * Notes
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

    public DevelopmentInfo() {
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getFilmId() {
        return filmId;
    }

    public void setFilmId(String filmId) {
        this.filmId = filmId;
    }

    public String getIso() {
        return iso;
    }

    public void setIso(String iso) {
        this.iso = iso;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getDilution() {
        return dilution;
    }

    public void setDilution(String dilution) {
        this.dilution = dilution;
    }

    public String getDevelTime() {
        return develTime;
    }

    public void setDevelTime(String develTime) {
        this.develTime = develTime;
    }

    public String getDevelTemp() {
        return develTemp;
    }

    public void setDevelTemp(String develTemp) {
        this.develTemp = develTemp;
    }

    public String getStopBath() {
        return stopBath;
    }

    public void setStopBath(String stopBath) {
        this.stopBath = stopBath;
    }

    public String getStopTime() {
        return stopTime;
    }

    public void setStopTime(String stopTime) {
        this.stopTime = stopTime;
    }

    public String getFixer() {
        return fixer;
    }

    public void setFixer(String fixer) {
        this.fixer = fixer;
    }

    public String getFixTimeA() {
        return fixTimeA;
    }

    public void setFixTimeA(String fixTimeA) {
        this.fixTimeA = fixTimeA;
    }

    public String getFixTimeB() {
        return fixTimeB;
    }

    public void setFixTimeB(String fixTimeB) {
        this.fixTimeB = fixTimeB;
    }

    public String getFixRemovalTime() {
        return fixRemovalTime;
    }

    public void setFixRemovalTime(String fixRemovalTime) {
        this.fixRemovalTime = fixRemovalTime;
    }

    public String getFinalWashTime() {
        return finalWashTime;
    }

    public void setFinalWashTime(String finalWashTime) {
        this.finalWashTime = finalWashTime;
    }

    public String getRinseAidTime() {
        return rinseAidTime;
    }

    public void setRinseAidTime(String rinseAidTime) {
        this.rinseAidTime = rinseAidTime;
    }

    public String getAgitationStart() {
        return agitationStart;
    }

    public void setAgitationStart(String agitationStart) {
        this.agitationStart = agitationStart;
    }

    public String getAgitationFurther() {
        return agitationFurther;
    }

    public void setAgitationFurther(String agitationFurther) {
        this.agitationFurther = agitationFurther;
    }

    public String getAgitationRepeat() {
        return agitationRepeat;
    }

    public void setAgitationRepeat(String agitationRepeat) {
        this.agitationRepeat = agitationRepeat;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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
