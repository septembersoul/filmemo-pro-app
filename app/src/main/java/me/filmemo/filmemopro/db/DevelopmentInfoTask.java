package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 01.12.2023.
 */

public class DevelopmentInfoTask extends AbstractCudTask<DevelopmentInfo> {

    public DevelopmentInfoTask(DB db, Action action, DevelopmentInfo[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<DevelopmentInfo> getDao() {
        return getDb().developmentInfoDao();
    }
}
