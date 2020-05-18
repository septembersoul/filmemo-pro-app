package me.filmemo.filmemopro.service;

import android.content.Intent;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.stream.JsonWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.filmemo.filmemopro.Constants;
import me.filmemo.filmemopro.FilmBackupVO;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.util.StorageUtil;
import me.filmemo.filmemopro.util.ZipManager;

/**
 * Background service for data backup.
 */
public class BackupService extends AbstractBackupService {

    public static final String BROADCAST_ACTION = "me.filmemo.filmemopro.service.BACKUP_RESULT";

    private Gson gson = new Gson();


    public BackupService() {}

    @Override
    protected String getBroadcastAction() {
        return BROADCAST_ACTION;
    }

    @Override
    protected String getSuccessNotificationTitle() {
        return getResources().getString(R.string.notif_backup_completed);
    }

    @Override
    protected String getFailedNotificationTitle() {
        return getResources().getString(R.string.notif_backup_failed);
    }

    @Override
    protected void doWork(@NonNull Intent workIntent) throws Exception {
        String fileName = createFileName();
        String jsonFileName = fileName + ".json";

        File jsonFile = createJsonFile(jsonFileName);
        writeJsonData(jsonFile);

        String zipFileName = fileName + ".zip";
        String zipPath = StorageUtil.getBackupTempDirPath() + "/" + zipFileName;
        ZipManager.zip(new String[]{jsonFile.getAbsolutePath()}, zipPath);
        (new File(zipPath)).renameTo(new File(StorageUtil.getBackupDirPath() + "/" + zipFileName));
    }

    /**
     * Creates new JSON file which will contain objects exported from DB.
     *
     * @param fileName File name
     * @return Created file
     * @throws IOException If failed to create file
     */
    private File createJsonFile(String fileName) throws IOException {
        File dir = flushTmpDir();
        File file = new File(dir, fileName);
        boolean newFile = file.createNewFile();
        if(!newFile) {
            throw new IOException("Failed to create file: " + file.getAbsolutePath());
        }
        return file;
    }

    /**
     * Exports DB data into JSON file. Uses Gson stream writer to reduce memory consumption.
     *
     * @param jsonFile JSON file
     * @throws IOException In case of errors
     */
    private void writeJsonData(File jsonFile) throws IOException {
        DB database = DB.getDatabase(this);
        try (OutputStream outputStream = new FileOutputStream(jsonFile)) {
            try(JsonWriter writer = new JsonWriter(new OutputStreamWriter(outputStream, "UTF-8"))) {
                writer.beginObject();
                /////////////////////////////////
                writer.name(JsonProperties.FILMS);
                writer.beginArray();
                List<FilmRoll> films = database.filmRollDao().loadAllSync();
                for (FilmRoll film : films) {
                    FilmBackupVO backupVO = new FilmBackupVO();
                    backupVO.setFilm(film);
                    backupVO.setFrames(database.frameDao().loadAllSync(film.getId()));
                    gson.toJson(backupVO, FilmBackupVO.class, writer);
                }
                writer.endArray();

                writer.name(JsonProperties.CAMERAS);
                writer.beginArray();
                List<Camera> cameras = database.cameraDao().loadAllSync();
                for (Camera camera : cameras) {
                    gson.toJson(camera, Camera.class, writer);
                }
                writer.endArray();

                writer.name(JsonProperties.LENSES);
                writer.beginArray();
                List<Lens> lenses = database.lensDao().loadAllSync();
                for (Lens l : lenses) {
                    gson.toJson(l, Lens.class, writer);
                }
                writer.endArray();

                writer.name(JsonProperties.FILTERS);
                writer.beginArray();
                List<Filter> filters = database.filterDao().loadAllSync();
                for (Filter f : filters) {
                    gson.toJson(f, Filter.class, writer);
                }
                writer.endArray();

                writer.name(JsonProperties.CHEMISTRY);
                writer.beginArray();
                List<Chemistry> chemistry = database.chemistryDao().loadAllSync();
                for (Chemistry f : chemistry) {
                    gson.toJson(f, Chemistry.class, writer);
                }
                writer.endArray();

                writer.name(JsonProperties.DEV_INFO);
                writer.beginArray();
                List<DevelopmentInfo> dev = database.developmentInfoDao().loadAllSync();
                for (DevelopmentInfo f : dev) {
                    gson.toJson(f, DevelopmentInfo.class, writer);
                }
                writer.endArray();
                ////////////////////////////////
                writer.endObject();
            }
        }
    }

    /**
     * Generates file name based on date pattern.
     *
     * @return File name
     */
    private String createFileName() {
        return Constants.BACKUP_NAME_PREFIX + (new SimpleDateFormat(StorageUtil.FILE_NAME_DATE_PATTERN, Locale.getDefault()))
                .format(Calendar.getInstance().getTime());
    }

}
