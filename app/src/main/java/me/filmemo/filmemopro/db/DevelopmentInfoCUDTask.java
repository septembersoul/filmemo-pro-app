package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2020-02-18.
 */

public class DevelopmentInfoCUDTask extends AbstractCUDAsyncTask<DevelopmentInfo> {

    public DevelopmentInfoCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<DevelopmentInfo> getDao() {
        return getDb().developmentInfoDao();
    }

}
