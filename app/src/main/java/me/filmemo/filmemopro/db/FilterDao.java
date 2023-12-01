package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-08-07.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * @author The New Medical Product Server LLC
 */
@Dao
public interface FilterDao extends ICudDao<Filter> {

    @Query("SELECT * FROM filters ORDER BY title ASC")
    LiveData<List<Filter>> loadAll();

    @Query("SELECT * FROM filters WHERE id = :id")
    LiveData<Filter> loadById(String id);

    @Query("SELECT * FROM filters WHERE id = :id")
    Filter loadByIdSync(String id);

    /**
     * Loads snapshot of all lenses synchronously
     * @return Lens list
     */
    @Query("SELECT * FROM filters")
    List<Filter> loadAllSync();

}
