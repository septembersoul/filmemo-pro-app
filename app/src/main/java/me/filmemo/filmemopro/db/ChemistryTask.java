package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

public class ChemistryTask extends AbstractCudTask<Chemistry> {

    public ChemistryTask(DB db, Action action, Chemistry[] dbEntries) {
        super(db, action, dbEntries);
    }

    @Override
    protected ICudDao<Chemistry> getDao() {
        return getDb().chemistryDao();
    }
}
