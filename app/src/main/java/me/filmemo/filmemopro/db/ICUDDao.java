package me.filmemo.filmemopro.db;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;

/**
 * Base interface for data access objects which provide CREATE/UPDATE/DELETE methods.
 *
 * @author Taras Kortunov 2019-03-06
 */
public interface ICUDDao<T> {

    @Insert
    void insert(T... params);

    @Update
    void update(T... params);

    @Delete
    void delete(T... params);

}
