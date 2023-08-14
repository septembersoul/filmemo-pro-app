package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 13.08.2023.
 */

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.print.PdfConverter;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.preference.PreferenceManager;
import androidx.work.Data;
import androidx.work.WorkerParameters;

import java.io.FileNotFoundException;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.ReadOnlyStorageException;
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
 * Exports film data to PDF file.
 * Accepts film ID as {@link #DATA_FILM_ID} parameter.
 * Output data contains newly created file's URI string as {@link #DATA_FILE_URI} parameter.
 *
 * @see #DATA_FILM_ID
 */
public class PdfExportWorker extends BaseWorker {

    public static final String DATA_FILM_ID = "filmId";
    private final StorageManager storageManager;
    private final DB database;

    public PdfExportWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        storageManager = new StorageManager(getApplicationContext());
        database = DB.getDatabase(getApplicationContext());
    }

    @NonNull
    @Override
    public Result doWork() {
        String message = "";
        Resources resources = getApplicationContext().getResources();
        try {
            DocumentFile file = handleWork();
            Data.Builder dataBuilder = new Data.Builder();
            dataBuilder.putString(DATA_FILE_URI, file.getUri().toString());
            postStatus(getApplicationContext().getString(R.string.notif_pdf_export_completed), "", 700);
            return Result.success(dataBuilder.build());
        } catch (FileNotFoundException ex) {
            message = resources.getString(R.string.error_file_not_found);
        } catch (ReadOnlyStorageException ex) {
            message = resources.getString(R.string.error_storage_not_writable);
        } catch (StorageException ex) {
            message = resources.getString(R.string.error_storage_dir_undefined);
        } catch (Exception ex) {
            message = getApplicationContext().getString(R.string.notif_pdf_export_failed);
        }
        Data.Builder dataBuilder = new Data.Builder();
        dataBuilder.putString(DATA_ERROR_MESSAGE, message);
        String title = getApplicationContext().getString(R.string.notif_pdf_export_failed);
        if(message.equals(title)) message = "";
        postStatus(title, message, 700);
        return Result.failure(dataBuilder.build());
    }

    protected DocumentFile handleWork() throws Exception {
        String filmId = getInputData().getString(DATA_FILM_ID);
        if(StringUtil.isBlank(filmId)) {
            throw new IllegalArgumentException("Film ID is undefined");
        }
        FilmRoll film = database.filmRollDao().loadByIdSync(filmId);
        List<Frame> frames = database.frameDao().loadAllSync(filmId);
        DevelopmentInfo developmentInfo = database.developmentInfoDao().forFilmSync(filmId);

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        FilmHtmlGenerator generator = new FilmHtmlGenerator(film, frames, developmentInfo,
                getApplicationContext().getResources(), preferences);
        String html = generator.html();
        DocumentFile file = createFile(film);

        PdfConverter converter = PdfConverter.getInstance();
        converter.convert(getApplicationContext(), html, file);

        return file;
    }

    private DocumentFile createFile(FilmRoll filmRoll) throws StorageException {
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

}
