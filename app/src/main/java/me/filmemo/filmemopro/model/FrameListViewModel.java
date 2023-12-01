package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-10-03.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.db.AbstractCUDAsyncTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DbResult;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.ICUDTaskCallback;
import me.filmemo.filmemopro.db.ICudDao;

/**
 * @author OneDX LLC
 */
public class FrameListViewModel extends AndroidViewModel implements ICUDTaskCallback<DbResult> {

    private IViewModelListener<DbResult> modelListener;
    private LiveData<List<Frame>> frames;
    private LiveData<FilmRoll> film;
    private DB database;

    public FrameListViewModel(@NonNull Application application) {
        super(application);
        this.database = DB.getDatabase(getApplication());
    }

    public void init(String filmId) {
        if(frames == null) {
            frames = database.frameDao().framesForFilm(filmId);
            film = database.filmRollDao().loadById(filmId);
        }
    }

    public LiveData<List<Frame>> getFrames() {
        return frames;
    }

    public LiveData<FilmRoll> getFilm() {
        return film;
    }

    public void setModelListener(IViewModelListener<DbResult> modelListener) {
        this.modelListener = modelListener;
    }

    public void add(Frame frame) {
        new CUDAsyncTask(database, CUDAsyncTask.Action.CREATE, this).execute(frame);
    }

    public void update(Frame frame) {
        new CUDAsyncTask(database, CUDAsyncTask.Action.UPDATE, this).execute(frame);
    }

    public void delete(Frame frame) {
        new CUDAsyncTask(database, CUDAsyncTask.Action.DELETE,this).execute(frame);
    }

    @Override
    public void onTaskStarted() {
        if(modelListener != null) modelListener.onWorkStarted();
    }

    @Override
    public void onTaskFinished(DbResult dbResult) {
        if(modelListener != null) modelListener.onWorkFinished(dbResult);
    }

    private static class CUDAsyncTask extends AbstractCUDAsyncTask<Frame> {

        public CUDAsyncTask(DB db, Action action) {
            super(db, action);
        }

        public CUDAsyncTask(DB db, Action action, ICUDTaskCallback<DbResult> taskCallback) {
            super(db, action, taskCallback);
        }

        @Override
        protected ICudDao<Frame> getDao() {
            return getDb().frameDao();
        }

    }
}
