package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-05-15.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * @author The New Medical Product Server LLC
 */
@Dao
public interface CameraDao extends ICudDao<Camera> {

    @Query("SELECT * FROM cameras ORDER BY title ASC")
    LiveData<List<Camera>> loadAll();

    @Query("SELECT * FROM cameras WHERE `id`=:id")
    LiveData<Camera> loadById(final String id);

    /**
     * Loads entry synchronously.
     * @param id Camera ID
     * @return Camera entry
     */
    @Query("SELECT * FROM cameras WHERE `id`=:id")
    Camera loadByIdSync(final String id);

    /**
     * Loads snapshot of all lenses synchronously.
     * @return Camera list
     */
    @Query("SELECT * FROM cameras")
    List<Camera> loadAllSync();

}
