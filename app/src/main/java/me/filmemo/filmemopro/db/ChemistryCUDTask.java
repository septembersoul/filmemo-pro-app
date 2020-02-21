package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2020-02-19.
 */

/**
 * Create/Update/Delete task for chemistry entries.
 */
public class ChemistryCUDTask extends AbstractCUDAsyncTask<Chemistry> {

    public ChemistryCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<Chemistry> getDao() {
        return getDb().chemistryDao();
    }
}
