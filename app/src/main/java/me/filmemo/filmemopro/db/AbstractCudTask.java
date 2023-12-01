package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import java.util.concurrent.Callable;

public abstract class AbstractCudTask<T> implements Callable<Void> {

    private final DB db;
    private final Action action;
    private final T[] dbEntries;

    public enum Action {
        CREATE, UPDATE, DELETE
    }

    public AbstractCudTask(DB db, Action action, T[] dbEntries) {
        this.db = db;
        this.action = action;
        this.dbEntries = dbEntries;
    }

    @Override
    public Void call() throws Exception {
        ICudDao<T> dao = getDao();
        switch (getAction()) {
            case CREATE:
                dao.insert(dbEntries);
                break;
            case DELETE:
                dao.delete(dbEntries);
                break;
            case UPDATE:
                dao.update(dbEntries);
                break;
        }
        return null;
    }

    //////////////////////////////////////////

    protected DB getDb() {
        return db;
    }

    protected Action getAction() {
        return action;
    }

    protected abstract ICudDao<T> getDao();
}
