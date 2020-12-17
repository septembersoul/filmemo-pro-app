package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-09-10.
 */

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.RawQuery;
import androidx.sqlite.db.SupportSQLiteQuery;

import java.util.List;

@Dao
public interface FilmRollDao extends ICUDDao<FilmRoll> {

    @Query("SELECT * FROM film_rolls ORDER BY created DESC")
    LiveData<List<FilmRoll>> loadAll();

    @RawQuery(observedEntities = FilmRoll.class)
    LiveData<List<FilmRoll>> filteredList(SupportSQLiteQuery query);

    @Query("SELECT * FROM film_rolls WHERE `id`=:id")
    LiveData<FilmRoll> loadById(final String id);

    /**
     * Loads entry synchronously.
     * @param id Film ID
     * @return Film entry
     */
    @Query("SELECT * FROM film_rolls WHERE `id`=:id")
    FilmRoll loadByIdSync(final String id);

    /**
     * Loads snapshot of all lenses synchronously
     * @return Lens list
     */
    @Query("SELECT * FROM film_rolls")
    List<FilmRoll> loadAllSync();

}
