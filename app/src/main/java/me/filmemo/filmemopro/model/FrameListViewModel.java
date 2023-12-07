package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2018-10-03.
 */

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;

import me.filmemo.filmemopro.async.TaskRunner;
import me.filmemo.filmemopro.db.AbstractCudTask;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.ICudDao;

/**
 * @author OneDX LLC
 */
public class FrameListViewModel extends BaseViewModelWithDatabase {

    private LiveData<List<Frame>> frames;
    private LiveData<FilmRoll> film;

    public FrameListViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(String filmId) {
        if(frames == null) {
            frames = getDatabase().frameDao().framesForFilm(filmId);
            film = getDatabase().filmRollDao().loadById(filmId);
        }
    }

    public LiveData<List<Frame>> getFrames() {
        return frames;
    }

    public LiveData<FilmRoll> getFilm() {
        return film;
    }

    public void add(Frame frame, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new CUDTask(getDatabase(), AbstractCudTask.Action.CREATE, new Frame[]{frame}),
                listener
        );
    }

    public void update(Frame frame, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new CUDTask(getDatabase(), AbstractCudTask.Action.UPDATE, new Frame[]{frame}),
                listener
        );
    }

    public void delete(Frame frame, TaskRunner.TaskListener<Void> listener) {
        getTaskRunner().executeAsync(
                new CUDTask(getDatabase(), AbstractCudTask.Action.DELETE, new Frame[]{frame}),
                listener
        );
    }

    private static class CUDTask extends AbstractCudTask<Frame> {

        public CUDTask(DB db, Action action, Frame[] dbEntries) {
            super(db, action, dbEntries);
        }

        @Override
        protected ICudDao<Frame> getDao() {
            return getDb().frameDao();
        }

    }
}
