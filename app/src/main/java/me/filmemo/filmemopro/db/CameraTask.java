package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

public class CameraTask extends AbstractCudTask<Camera> {

    public CameraTask(DB db, Action action, Camera[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<Camera> getDao() {
        return getDb().cameraDao();
    }
}
