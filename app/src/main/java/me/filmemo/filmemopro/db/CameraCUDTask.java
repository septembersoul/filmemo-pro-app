package me.filmemo.filmemopro.db;

/**
 * @author Taras Kortunov 2019-05-28
 */
public class CameraCUDTask extends AbstractCUDAsyncTask<Camera> {

    public CameraCUDTask(DB db, Action action) {
        super(db, action);
    }

    @Override
    protected ICUDDao<Camera> getDao() {
        return getDb().cameraDao();
    }
}
