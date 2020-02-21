package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-05-15.
 */

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * @author The New Medical Product Server LLC
 */
@Database(
        entities = {
                Camera.class,
                Lens.class,
                Filter.class,
                FilmRoll.class,
                Frame.class,
                DevelopmentInfo.class,
                Chemistry.class
        },
        version = 1
)
public abstract class DB extends RoomDatabase {

    private static DB INSTANCE;
    private static final String NAME = "filmemo_db";

    public static DB getDatabase(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(), DB.class, NAME)
//                    .addMigrations(MIGRATION_9_10)
                    .build();
        }
        return INSTANCE;
    }

    public abstract CameraDao cameraDao();

    public abstract LensDao lensDao();

    public abstract  FilterDao filterDao();

    public abstract FilmRollDao filmRollDao();

    public abstract FrameDao frameDao();

    public abstract DevelopmentInfoDao developmentInfoDao();

    public abstract ChemistryDao chemistryDao();

//    private static final Migration MIGRATION_9_10 = new Migration(9, 10) {
//        @Override
//        public void migrate(@NonNull SupportSQLiteDatabase database) {
//            database.execSQL("CREATE INDEX filmId ON frames(filmId);");
//        }
//    };

}
