package me.filmemo.filmemopro.db;

/**
 * @author Taras Kortunov 2019-05-29
 */
public class FilterCUDTask extends AbstractCUDAsyncTask<Filter> {

    public FilterCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<Filter> getDao() {
        return getDb().filterDao();
    }
}
