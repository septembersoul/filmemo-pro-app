package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 23.06.2020.
 */

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.LifecycleOwner;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.google.android.material.snackbar.Snackbar;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.service.BaseWorker;
import me.filmemo.filmemopro.service.PdfExportWorker;

/**
 * PDF exporter for film data.
 * Should be used within activities and similar contexts.
 *
 * @see me.filmemo.filmemopro.activities.MainActivity Usage example
 */
public class FilmExporter {

    //private static final int EXPORT_JOB_ID = 7777;

    private Context context;
    private View coordinatorView;

    public FilmExporter(Context context, View coordinatorView) {
        this.context = context;
        this.coordinatorView = coordinatorView;
    }

//    public void init() {
//        IntentFilter filter = new IntentFilter(PdfExportService.BROADCAST_ACTION);
//        LocalBroadcastManager.getInstance(context).registerReceiver(initReceivers(), filter);
//    }

    public void destroy() {
        //TODO replace this class with something else.
        // destroy() method may be called before worker finishes execution.
        context = null;
        coordinatorView = null;
    }

    public void exportToPDF(String filmId) {
        WorkManager workerManager = WorkManager.getInstance(context);
        //DocumentFile.fromTreeUri(applicationContext, uri);
        OneTimeWorkRequest.Builder builder = new OneTimeWorkRequest.Builder(PdfExportWorker.class);
        Data.Builder dataBuilder = new Data.Builder();
        dataBuilder.putString(PdfExportWorker.DATA_FILM_ID, filmId);
        OneTimeWorkRequest request = builder.setInputData(dataBuilder.build()).build();

        workerManager.getWorkInfoByIdLiveData(request.getId())
                .observe((LifecycleOwner) context, workInfo -> {
                    if( context != null ) {
                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                            Uri filePath = Uri.parse(workInfo.getOutputData().getString(BaseWorker.DATA_FILE_URI));
                            Snackbar snackbar = Snackbar.make(coordinatorView,
                                    R.string.notif_pdf_export_completed, Snackbar.LENGTH_LONG);
                            if (filePath != null) {
                                snackbar.setAction(R.string.menu_view, v -> openFile(filePath));
                            }
                            snackbar.setActionTextColor(context.getResources().getColor(R.color.mainGreen));
                            snackbar.show();
                        } else if (workInfo.getState() == WorkInfo.State.FAILED) {
                            String mess = workInfo.getOutputData().getString(BaseWorker.DATA_ERROR_MESSAGE);
                            Toast.makeText(context, mess, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        workerManager.enqueue(request);
    }

    public void openFile(Uri filePath) {
        //Uri selectedUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", new File(filePath));
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(filePath, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            context.startActivity(Intent.createChooser(intent, context.getResources().getString(R.string.chooser_open_file)));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(context, context.getResources().getString(R.string.error_no_matching_apps), Toast.LENGTH_SHORT)
                    .show();
        }
    }

//    private BroadcastReceiver initReceivers() {
//        return new BroadcastReceiver() {
//            @Override
//            public void onReceive(Context context, Intent intent) {
//                boolean status = intent.getBooleanExtra(PdfExportService.EXTRA_STATUS, false);
//                String message = intent.getStringExtra(PdfExportService.EXTRA_STATUS_MESS);
//                if(!status) {
//                    if(StringUtil.isBlank(message)) message = context.getResources().getString(R.string.notif_pdf_export_failed);
//                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
//                } else {
//                    Uri filePath = Uri.parse(intent.getStringExtra(PdfExportService.EXTRA_FILE_URI));
//                    Snackbar snackbar = Snackbar.make(coordinatorView,
//                            R.string.notif_pdf_export_completed, Snackbar.LENGTH_LONG);
//                    if(filePath != null) {
//                        snackbar.setAction(R.string.menu_view, v -> openFile(filePath));
//                    }
//                    snackbar.setActionTextColor(context.getResources().getColor(R.color.mainGreen));
//                    snackbar.show();
//                }
//            }
//        };
//    }

}
