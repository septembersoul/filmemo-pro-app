package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2020-02-19.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

/**
 * Data access object for chemistry entries.
 */
@Dao
public interface ChemistryDao extends ICUDDao<Chemistry> {

    @Query("SELECT * FROM chemistry ORDER BY brand ASC, type ASC")
    LiveData<List<Chemistry>> loadAll();

    @Query("SELECT * FROM chemistry WHERE id = :id")
    LiveData<Chemistry> loadById(String id);

    @Query("SELECT * FROM chemistry WHERE type = :type")
    LiveData<List<Chemistry>> loadByType(String type);

    /**
     * Loads entry synchronously.
     * @param id ID
     * @return Chemistry entry
     */
    @Query("SELECT * FROM chemistry WHERE id = :id")
    Chemistry loadByIdSync(String id);

    /**
     * Loads snapshot of all lenses synchronously
     * @return Chemistry list
     */
    @Query("SELECT * FROM chemistry")
    List<Chemistry> loadAllSync();

}
