package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 30.05.2020.
 */

import android.content.Intent;
import android.content.SharedPreferences;
import android.print.PdfConverter;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.PreferenceManager;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.ReadOnlyStorageException;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.FilmHtmlGenerator;
import me.filmemo.filmemopro.util.StorageManager;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * PDF export service for film data.
 * @deprecated
 */
public class PdfExportService extends AbstractService {

    public static final String EXTRA_FILE_URI = "me.filmemo.filmemopro.service.PdfExportService.FILE_PATH";
    public static final String EXTRA_STATUS = "me.filmemo.filmemopro.service.PdfExportService.STATUS";
    public static final String EXTRA_STATUS_MESS = "me.filmemo.filmemopro.service.PdfExportService.STATUS_MESSAGE";
    public static final String BROADCAST_ACTION = "me.filmemo.filmemopro.service.PdfExportService.EXPORT_RESULT";

//    private final StorageManager storageManager;

//    public PdfExportService() {
//        storageManager = new StorageManager(getApplicationContext());
//    }

    @Override
    protected void onHandleWork(@NonNull Intent intent) {
        boolean failed = false;
        String message = "";
        DocumentFile file = null;
        try {
            file = doWork(intent);
        } catch (FileNotFoundException ex) {
            failed = true;
            message = getResources().getString(R.string.error_file_not_found);
        } catch (ReadOnlyStorageException ex) {
            failed = true;
            message = getResources().getString(R.string.error_storage_not_writable);
        } catch (Exception ex) {
            failed = true;
        }

        postStatus(failed, message);
        broadcastIntent(!failed, message, file);
    }

    protected DocumentFile doWork(@NonNull Intent workIntent) throws Exception {
        String filmId = workIntent.getStringExtra(StdExtras.EXTRA_ID);
        if(StringUtil.isBlank(filmId)) {
            throw new IllegalArgumentException("Film ID is undefined");
        }
        DB database = DB.getDatabase(this);
        FilmRoll film = database.filmRollDao().loadByIdSync(filmId);
        List<Frame> frames = database.frameDao().loadAllSync(filmId);
        DevelopmentInfo developmentInfo = database.developmentInfoDao().forFilmSync(filmId);

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        FilmHtmlGenerator generator = new FilmHtmlGenerator(film, frames, developmentInfo, getResources(), preferences);
        String html = generator.html();
        DocumentFile file = createFile(film);

        PdfConverter converter = PdfConverter.getInstance();
        converter.convert(getApplicationContext(), html, file);

        return file;

//        try (FileOutputStream stream = new FileOutputStream(file)) {
//            stream.write(html.getBytes());
//        }
    }

    private DocumentFile createFile(FilmRoll filmRoll) throws IOException, StorageException {
        StorageManager storageManager = new StorageManager(getApplicationContext());
        DocumentFile exportDir = storageManager.getExportDir();
        String name = filmRoll.getDescription().replaceAll("[^\\p{Alpha}\\d]", "_");
        if(StringUtil.isBlank(name)) name = "film_";
        name += "_" + DateUtil.formatDate(
                filmRoll.getCreated(),
                DateUtil.FORMAT_DATE_DEFAULT,
                filmRoll.getTimeZoneId()
        );
        return exportDir.createFile("application/pdf", name);
    }

    protected void broadcastIntent(boolean status, String message, DocumentFile file) {
        Intent localIntent = new Intent()
                .setAction(BROADCAST_ACTION)
                .putExtra(EXTRA_STATUS, status)
                .putExtra(EXTRA_STATUS_MESS, message);
        if(file != null) {
            localIntent.putExtra(EXTRA_FILE_URI, file.getUri().toString());
        }
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(localIntent);
    }

    /**
     * Posts status to notification bar.
     *
     * @param failed TRUE if process failed
     * @param message Additional message text
     */
    protected void postStatus(boolean failed, String message) {
        String title = failed
                ? getResources().getString(R.string.notif_pdf_export_failed)
                : getResources().getString(R.string.notif_pdf_export_completed);
        postStatus(title, message, 610);
    }
}
