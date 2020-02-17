package me.filmemo.filmemopro.db;

/**
 * @author Taras Kortunov 2019-05-26
 */
public class FilmCUDTask extends AbstractCUDAsyncTask<FilmRoll> {

    public FilmCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<FilmRoll> getDao() {
        return getDb().filmRollDao();
    }
}
