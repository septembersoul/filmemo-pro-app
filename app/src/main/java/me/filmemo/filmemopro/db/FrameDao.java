package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-09-10.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * @author OneDX LLC
 */
@Dao
public interface FrameDao extends ICUDDao<Frame> {

    @Query("SELECT * FROM frames WHERE filmId=:filmId ORDER BY number ASC")
    LiveData<List<Frame>> framesForFilm(final String filmId);

//    @Query("SELECT COUNT(id) FROM frames WHERE filmId=:filmId")
//    int countFilmFrames(final int filmId);

    @Query("SELECT * FROM frames WHERE 1 ORDER BY id ASC")
    LiveData<List<Frame>> allFrames();

    @Query("SELECT * FROM frames WHERE id = :id")
    LiveData<Frame> loadById(String id);

    /**
     * Loads entry synchronously.
     * @param id Frame ID
     * @return Frame entry
     */
    @Query("SELECT * FROM frames WHERE id = :id")
    Frame loadByIdSync(String id);

    /**
     * Loads snapshot of all lenses for backup
     * @return Lens list
     */
    @Query("SELECT * FROM frames WHERE filmId=:filmId")
    List<Frame> loadAllSync(final String filmId);

}
