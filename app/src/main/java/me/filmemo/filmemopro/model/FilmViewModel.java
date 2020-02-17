package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * View model for film details activity.
 *
 * @author Taras Kortunov 2019-05-02
 */
public class FilmViewModel extends AndroidViewModel {

    private LiveData<FilmRoll> liveFilm;
    private final MutableLiveData<String> date = new MutableLiveData<>();
    private String filmId;
    private final DB database;

    public FilmViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
    }

    public void setFilmId(String filmId) {
        this.filmId = filmId;
    }

//    public void setFilm(FilmRoll film) {
//        this.liveFilm.setValue(film);
//        formatDateTime(film);
//    }

    public LiveData<FilmRoll> getLiveFilm() {
        if(!StringUtil.isBlank(filmId) && liveFilm == null) {
            liveFilm = database.filmRollDao().loadById(filmId);
        }
        return liveFilm;
    }

    public MutableLiveData<String> getDate() {
        return date;
    }

    public void onFilmLoaded() {
        if(liveFilm.getValue() != null) {
            formatDateTime(liveFilm.getValue());
        }
    }

    private void formatDateTime(FilmRoll film) {
        date.setValue(DateUtil.formatDate(film.getCreated(), DateUtil.FORMAT_DATE_TIME_DEFAULT, film.getTimeZoneId()));
    }

}
