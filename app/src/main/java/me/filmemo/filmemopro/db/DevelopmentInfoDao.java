package me.filmemo.filmemopro.db;

/*
 * Created by Taras Kortunov on 2020-02-18.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * Data access object for film development entries.
 */
@Dao
public interface DevelopmentInfoDao extends ICudDao<DevelopmentInfo> {

    @Query("SELECT * FROM film_development WHERE id = :id")
    LiveData<DevelopmentInfo> loadById(String id);

    @Query("SELECT * FROM film_development WHERE filmId=:filmId LIMIT 1")
    LiveData<DevelopmentInfo> forFilm(final String filmId);

    @Query("SELECT * FROM film_development WHERE filmId=:filmId LIMIT 1")
    DevelopmentInfo forFilmSync(final String filmId);

    /**
     * Loads entry synchronously.
     * @param id ID
     * @return Chemistry entry
     */
    @Query("SELECT * FROM film_development WHERE id = :id")
    DevelopmentInfo loadByIdSync(String id);

    /**
     * Loads snapshot of all lenses for backup
     * @return List of development entries
     */
    @Query("SELECT * FROM film_development")
    List<DevelopmentInfo> loadAllSync();

}
