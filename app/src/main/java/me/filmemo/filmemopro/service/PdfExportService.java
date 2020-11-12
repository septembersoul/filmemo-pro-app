package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 30.05.2020.
 */

import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.PreferenceManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import io.github.lucasfsc.html2pdf.Html2Pdf;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.ReadOnlyStorageException;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.FilmHtmlGenerator;
import me.filmemo.filmemopro.util.StorageUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * PDF export service for film data.
 */
public class PdfExportService extends AbstractService {

    public static final String EXTRA_FILE_PATH = "me.filmemo.filmemopro.service.PdfExportService.FILE_PATH";
    public static final String EXTRA_STATUS = "me.filmemo.filmemopro.service.PdfExportService.STATUS";
    public static final String EXTRA_STATUS_MESS = "me.filmemo.filmemopro.service.PdfExportService.STATUS_MESSAGE";
    public static final String BROADCAST_ACTION = "me.filmemo.filmemopro.service.PdfExportService.EXPORT_RESULT";

    @Override
    protected void onHandleWork(@NonNull Intent intent) {
        boolean failed = false;
        String message = "";
        File file = null;
        try {
            if (!StorageUtil.isExternalStorageWritable()) {
                throw new ReadOnlyStorageException();
            } else {
                file = doWork(intent);
            }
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

    protected File doWork(@NonNull Intent workIntent) throws Exception {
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
        createDirs();
        File file = createFile(film);

        Html2Pdf converter = new Html2Pdf.Companion.Builder().context(this)
                .file(file)
                .html(html)
                .build();
        converter.convertToPdf();

        return file;

//        try (FileOutputStream stream = new FileOutputStream(file)) {
//            stream.write(html.getBytes());
//        }
    }

    private void createDirs() {
        File dir = new File(StorageUtil.getExportDirPath());
        if(!dir.exists()) {
            dir.mkdirs();
        }
    }

    private File createFile(FilmRoll filmRoll) throws IOException {
        String name = filmRoll.getDescription().replaceAll("[^\\p{Alpha}\\d]", "_");
        if(StringUtil.isBlank(name)) name = "film_";
        name += "_" + DateUtil.formatDate(filmRoll.getCreated(), DateUtil.FORMAT_DATE_DEFAULT, filmRoll.getTimeZoneId());

        File f = null; int counter = 0;
        do {
            String newName = name;
            if(f != null)  {
                newName += "_" + counter;
                counter++;
            }
            f = new File(StorageUtil.getExportDirPath() + "/" + newName + ".pdf");
        } while (f.exists());
        f.createNewFile();
        return f;
    }

    protected void broadcastIntent(boolean status, String message, File file) {
        Intent localIntent = new Intent()
                .setAction(BROADCAST_ACTION)
                .putExtra(EXTRA_STATUS, status)
                .putExtra(EXTRA_STATUS_MESS, message);
        if(file != null) {
            localIntent.putExtra(EXTRA_FILE_PATH, file.getAbsolutePath());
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
