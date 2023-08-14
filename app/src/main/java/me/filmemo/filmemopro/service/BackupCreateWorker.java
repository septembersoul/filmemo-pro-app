package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 12.08.2023.
 */

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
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
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.StorageManager;
import me.filmemo.filmemopro.util.ZipManager;

/**
 * Creates new local data backup.
 */
public class BackupCreateWorker extends AbstractBackupWorker {

    private final Gson gson = new Gson();

    public BackupCreateWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @Override
    protected String getErrorMessage() {
        return getApplicationContext().getString(R.string.notif_backup_failed);
    }

    @Override
    protected String getSuccessMessage() {
        return getApplicationContext().getString(R.string.notif_backup_completed);
    }

    @Override
    protected void handleWork() throws Exception {
        DocumentFile backupDir = getStorageManager().getBackupDir();
        String fileName = createFileName();
        String jsonFileName = fileName + ".json";

        DocumentFile jsonFile = createJsonFile(jsonFileName);
        writeJsonData(jsonFile);

        String zipFileName = fileName + ".zip";
        ZipManager.zip(
                getApplicationContext(),
                new DocumentFile[]{jsonFile},
                backupDir,
                zipFileName
        );
    }

    /**
     * Creates new JSON file which will contain objects exported from DB.
     *
     * @param fileName File name
     * @return Created file
     * @throws IOException If failed to create file
     */
    private DocumentFile createJsonFile(String fileName) throws IOException, StorageException {
        DocumentFile dir = flushTmpDir();
        DocumentFile file = dir.createFile("application/json", fileName);
        if (file == null || !file.exists()) {
            throw new IOException("Failed to create temp file: " + fileName);
        }
        return file;
    }

    /**
     * Exports DB data into JSON file. Uses Gson stream writer to reduce memory consumption.
     *
     * @param jsonFile JSON file
     * @throws IOException In case of errors
     */
    private void writeJsonData(DocumentFile jsonFile) throws IOException {
        DB database = getDatabase();
        try (OutputStream outputStream = getApplicationContext().getContentResolver().openOutputStream(jsonFile.getUri())) {
            try (JsonWriter writer = new JsonWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
                writer.beginObject();
                /////////////////////////////////
                writer.name(AbstractBackupService.JsonProperties.FILMS);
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
        return Constants.BACKUP_NAME_PREFIX + (new SimpleDateFormat(StorageManager.FILE_NAME_DATE_PATTERN, Locale.getDefault()))
                .format(Calendar.getInstance().getTime());
    }

}
