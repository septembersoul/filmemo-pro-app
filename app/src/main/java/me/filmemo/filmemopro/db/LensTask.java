package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

public class LensTask extends AbstractCudTask<Lens> {

    public LensTask(DB db, Action action, Lens[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<Lens> getDao() {
        return getDb().lensDao();
    }
}
