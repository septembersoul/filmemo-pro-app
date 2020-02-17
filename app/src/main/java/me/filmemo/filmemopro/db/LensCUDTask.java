package me.filmemo.filmemopro.db;

/**
 * @author Taras Kortunov 2019-05-30
 */
public class LensCUDTask extends AbstractCUDAsyncTask<Lens> {

    public LensCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<Lens> getDao() {
        return getDb().lensDao();
    }
}
