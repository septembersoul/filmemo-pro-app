package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-10-03.
 */

import android.os.AsyncTask;

/**
 * @author OneDX LLC
 */
@Deprecated
public abstract class AbstractCUDAsyncTask<T> extends AsyncTask<T, Integer, DbResult> {

    private DB db;
    private Action action;
    private final DbResult result = new DbResult();
    private ICUDTaskCallback<DbResult> taskCallback;
    public enum Action {
        CREATE, UPDATE, DELETE
    }

    public AbstractCUDAsyncTask(DB db, Action action) {
        this.db = db;
        this.action = action;
    }

    public AbstractCUDAsyncTask(DB db, Action action, ICUDTaskCallback<DbResult> taskCallback) {
        this.db = db;
        this.action = action;
        this.taskCallback = taskCallback;
    }

    public void setTaskCallback(ICUDTaskCallback<DbResult> taskCallback) {
        this.taskCallback = taskCallback;
    }

    protected DB getDb() {
        return db;
    }

    protected Action getAction() {
        return action;
    }

    protected DbResult getResult() {
        return result;
    }

    protected abstract ICudDao<T> getDao();

    @Override
    protected DbResult doInBackground(T... params) {
        DbResult result = new DbResult();
        try {
            ICudDao<T> dao = getDao();
            switch (getAction()) {
                case CREATE:
                    dao.insert(params);
                    break;
                case DELETE:
                    dao.delete(params);
                    break;
                case UPDATE:
                    dao.update(params);
                    break;
            }
        } catch (Exception ex) {
            result.setStatus(DbResult.STATUS_ERROR);
            result.setMessage(ex.getMessage());
        }
        return result;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        if(taskCallback != null) taskCallback.onTaskStarted();
    }

    @Override
    protected void onPostExecute(DbResult dbResult) {
        super.onPostExecute(dbResult);
        if(taskCallback != null) taskCallback.onTaskFinished(dbResult);
    }
}
