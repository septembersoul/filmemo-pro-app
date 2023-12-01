package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-07-31.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * @author The New Medical Product Server LLC
 */
@Dao
public interface LensDao extends ICudDao<Lens> {

    @Query("SELECT * FROM lenses ORDER BY title ASC")
    LiveData<List<Lens>> loadAll();

    @Query("SELECT * FROM lenses WHERE id = :id")
    LiveData<Lens> loadById(String id);

    /**
     * Loads entry synchronously.
     * @param id Lens ID
     * @return Lens entry
     */
    @Query("SELECT * FROM lenses WHERE id = :id")
    Lens loadByIdSync(String id);

    /**
     * Loads snapshot of all lenses synchronously
     * @return Lens list
     */
    @Query("SELECT * FROM lenses")
    List<Lens> loadAllSync();

}
