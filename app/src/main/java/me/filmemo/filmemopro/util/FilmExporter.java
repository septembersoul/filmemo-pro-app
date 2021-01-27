package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 23.06.2020.
 */

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import androidx.core.app.JobIntentService;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.material.snackbar.Snackbar;

import java.io.File;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.service.PdfExportService;

/**
 * PDF exporter for film data.
 * Should be used within activities and similar contexts.
 *
 * @see me.filmemo.filmemopro.activities.FilmViewActivity Usage example
 */
public class FilmExporter {

    private static final int EXPORT_JOB_ID = 7777;

    private final Context context;
    private final View coordinatorView;

    public FilmExporter(Context context, View coordinatorView) {
        this.context = context;
        this.coordinatorView = coordinatorView;
    }

    public void init() {
        IntentFilter filter = new IntentFilter(PdfExportService.BROADCAST_ACTION);
        LocalBroadcastManager.getInstance(context).registerReceiver(initReceivers(), filter);
    }

    public void exportToPDF(String filmId) {
        Intent intent = new Intent();
        intent.putExtra(StdExtras.EXTRA_ID, filmId);
        JobIntentService.enqueueWork(context, PdfExportService.class, EXPORT_JOB_ID, intent);
    }

    public void openFile(String filePath) {
        Uri selectedUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", new File(filePath));
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(selectedUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (intent.resolveActivityInfo(context.getPackageManager(), 0) != null) {
            context.startActivity(intent);
        } else {
            Toast.makeText(context, R.string.error_cannot_open_file, Toast.LENGTH_LONG).show();
        }
    }

    private BroadcastReceiver initReceivers() {
        return new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean status = intent.getBooleanExtra(PdfExportService.EXTRA_STATUS, false);
                String message = intent.getStringExtra(PdfExportService.EXTRA_STATUS_MESS);
                if(!status) {
                    if(StringUtil.isBlank(message)) message = context.getResources().getString(R.string.notif_pdf_export_failed);
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                } else {
                    String filePath = intent.getStringExtra(PdfExportService.EXTRA_FILE_PATH);
                    Snackbar snackbar = Snackbar.make(coordinatorView,
                            R.string.notif_pdf_export_completed, Snackbar.LENGTH_LONG);
                    if(filePath != null) {
                        snackbar.setAction(R.string.menu_view, v -> openFile(filePath));
                    }
                    snackbar.setActionTextColor(context.getResources().getColor(R.color.mainGreen));
                    snackbar.show();
                }
            }
        };
    }

}
