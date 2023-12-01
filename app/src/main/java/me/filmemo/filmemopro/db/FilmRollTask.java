package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 01.12.2023.
 */

public class FilmRollTask extends AbstractCudTask<FilmRoll> {

    public FilmRollTask(DB db, Action action, FilmRoll[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<FilmRoll> getDao() {
        return getDb().filmRollDao();
    }

}
