package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 12.08.2023.
 */

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.CameraDao;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.db.ChemistryDao;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.DevelopmentInfoDao;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.FilmRollDao;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.FilterDao;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.FrameDao;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.db.LensDao;
import me.filmemo.filmemopro.util.ZipManager;

/**
 * Restores data from local backup
 */
public class BackupRestoreWorker extends AbstractBackupWorker {

    private final Gson gson = new Gson();
    /**
     * Filename pattern for JSON data file.
     */
    private final Pattern jsonNamePattern;

    public BackupRestoreWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        jsonNamePattern = Pattern.compile("^fmb_[0-9]{8}_[0-9]{6}.json$", Pattern.CASE_INSENSITIVE);
    }

    @Override
    protected String getErrorMessage() {
        return getApplicationContext().getString(R.string.notif_restore_failed);
    }

    @Override
    protected String getSuccessMessage() {
        return getApplicationContext().getString(R.string.notif_restore_completed);
    }

    @Override
    protected void handleWork() throws Exception {
        String filePath = getInputData().getString(DATA_FILE_URI);
        DocumentFile zipFile = DocumentFile.fromSingleUri(getApplicationContext(), Uri.parse(filePath));
        restoreFromFile(zipFile);
    }

    protected void restoreFromFile(DocumentFile zipFile) throws Exception {
        if(zipFile == null || !zipFile.exists()) {
            throw new FileNotFoundException();
        }
        //String name = zipFile.getName();
        flushTmpDir();
        DocumentFile backupTempDir = getStorageManager().getBackupTempDir();
        ZipManager.unzip(getApplicationContext(), zipFile, backupTempDir);
        //String jsonFileName = name.replace(".zip", ".json");
//        DocumentFile jsonFile = backupTempDir.findFile(jsonFileName);
        DocumentFile jsonFile = findJsonFile(backupTempDir);
        if(jsonFile == null || !jsonFile.exists())
            throw new FileNotFoundException();
        readJsonData(jsonFile);
    }

    private DocumentFile findJsonFile(DocumentFile backupTempDir) {
        DocumentFile[] documentFiles = backupTempDir.listFiles();
        for (DocumentFile f : documentFiles) {
            if (f.isFile()) {
                String fn = f.getName();
                if (fn != null) {
                    Matcher matcher;
                    matcher = jsonNamePattern.matcher(fn);
                    if (matcher.find()) {
                        return f;
                    }
                }
            }
        }
        return null;
    }

    private void readJsonData(DocumentFile file) throws IOException {
        try (InputStream inputStream = getApplicationContext().getContentResolver().openInputStream(file.getUri())) {
            try(JsonReader reader = new JsonReader(new InputStreamReader(inputStream))) {
                reader.beginObject();
                while (reader.hasNext()) {
                    String name = reader.nextName();
                    switch (name) {
                        case JsonProperties.FILMS:
                            readFilms(reader);
                            break;
                        case JsonProperties.CAMERAS:
                            readCameras(reader);
                            break;
                        case JsonProperties.LENSES:
                            readLenses(reader);
                            break;
                        case JsonProperties.FILTERS:
                            readFilters(reader);
                            break;
                        case JsonProperties.CHEMISTRY:
                            readChemistry(reader);
                            break;
                        case JsonProperties.DEV_INFO:
                            readDevelopment(reader);
                            break;
                        default:
                            reader.skipValue();
                    }
                }
                reader.endObject();
            }
        }
    }

    private void readFilms(JsonReader reader) throws IOException {
        FilmRollDao filmRollDao = getDatabase().filmRollDao();
        reader.beginArray();
        while (reader.hasNext()) {
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                if ("film".equals(name)) {
                    FilmRoll film = gson.fromJson(reader, FilmRoll.class);
                    FilmRoll existent = filmRollDao.loadByIdSync(film.getId());
                    if (existent == null) {
                        filmRollDao.insert(film);
                    }
                } else if ("frames".equals(name)) {
                    readFrames(reader);
                } else {
                    reader.skipValue();
                }
            }
            reader.endObject();
        }
        reader.endArray();
    }

    private void readFrames(JsonReader reader) throws IOException {
        FrameDao frameDao = getDatabase().frameDao();
        reader.beginArray();
        while (reader.hasNext()) {
            Frame frame = gson.fromJson(reader, Frame.class);
            if(frameDao.loadByIdSync(frame.getId()) == null) {
                frameDao.insert(frame);
            }
        }
        reader.endArray();
    }

    private void readCameras(JsonReader reader) throws IOException {
        CameraDao cameraDao = getDatabase().cameraDao();
        reader.beginArray();
        while (reader.hasNext()) {
            Camera camera = gson.fromJson(reader, Camera.class);
            if(cameraDao.loadByIdSync(camera.getId()) == null) {
                cameraDao.insert(camera);
            }
        }
        reader.endArray();
    }

    private void readLenses(JsonReader reader) throws IOException {
        LensDao dao = getDatabase().lensDao();
        reader.beginArray();
        while (reader.hasNext()) {
            Lens lens = gson.fromJson(reader, Lens.class);
            if(dao.loadByIdSync(lens.getId()) == null) {
                dao.insert(lens);
            }
        }
        reader.endArray();
    }

    private void readFilters(JsonReader reader) throws IOException {
        FilterDao dao = getDatabase().filterDao();
        reader.beginArray();
        while (reader.hasNext()) {
            Filter filter = gson.fromJson(reader, Filter.class);
            if(dao.loadByIdSync(filter.getId()) == null) {
                dao.insert(filter);
            }
        }
        reader.endArray();
    }

    private void readChemistry(JsonReader reader) throws IOException {
        ChemistryDao dao = getDatabase().chemistryDao();
        reader.beginArray();
        while (reader.hasNext()) {
            Chemistry object = gson.fromJson(reader, Chemistry.class);
            if(dao.loadByIdSync(object.getId()) == null) {
                dao.insert(object);
            }
        }
        reader.endArray();
    }

    private void readDevelopment(JsonReader reader) throws IOException {
        DevelopmentInfoDao dao = getDatabase().developmentInfoDao();
        reader.beginArray();
        while (reader.hasNext()) {
            DevelopmentInfo object = gson.fromJson(reader, DevelopmentInfo.class);
            if(dao.loadByIdSync(object.getId()) == null) {
                dao.insert(object);
            }
        }
        reader.endArray();
    }

}
