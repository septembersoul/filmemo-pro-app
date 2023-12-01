package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

public class FilterTask extends AbstractCudTask<Filter> {

    public FilterTask(DB db, Action action, Filter[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<Filter> getDao() {
        return getDb().filterDao();
    }
}
