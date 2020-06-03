package me.filmemo.filmemopro.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.JobIntentService;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.material.snackbar.Snackbar;

import java.io.File;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentDevelopmentViewBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentInfoViewModel;
import me.filmemo.filmemopro.service.PdfExportService;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * Viewer activity for film development information.
 */
public class DevelopmentViewActivity extends SecondaryDrawerActivity {

    private static final int EXPORT_JOB_ID = 7777;

    private String filmId;
    private DevelopmentInfoViewModel viewModel;

    private BroadcastReceiver exportReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ContentDevelopmentViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_development_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        viewModel = new ViewModelProvider(this).get(DevelopmentInfoViewModel.class);
        filmId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        viewModel.init(filmId);
        binding.setModel(viewModel);

        binding.getRoot().findViewById(R.id.editButton).setOnClickListener(v -> edit());

        initReceivers();
        IntentFilter filter = new IntentFilter(PdfExportService.BROADCAST_ACTION);
        LocalBroadcastManager.getInstance(this).registerReceiver(exportReceiver, filter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_dev_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.edit:
                edit();
                return true;
            case R.id.remove:
                remove();
                return true;
            case R.id.pdf:
                exportToPDF();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK) {
            Toast.makeText(
                    getApplicationContext(),
                    R.string.mess_data_saved,
                    Toast.LENGTH_LONG).show();
        }
    }

    private void edit() {
        Intent intent = new Intent(DevelopmentViewActivity.this, EditDevelopmentActivity.class);
        intent.putExtra(StdExtras.EXTRA_ID, filmId);
        intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, getIntent().getStringExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
        }
    }

    private void remove() {
        LiveData<DevelopmentInfo> developmentInfoLiveData = viewModel.getDevelopmentInfoLiveData();
        if(developmentInfoLiveData != null && developmentInfoLiveData.getValue() != null) {
            Resources resources = getResources();
            new AlertDialog.Builder(this)
                    .setTitle(resources.getString(R.string.dlg_remove_dev_info))
                    .setMessage("")
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                        viewModel.delete(developmentInfoLiveData.getValue());
                        finish();
                    })
                    .setNegativeButton(android.R.string.no, null).show();
        }
    }

    private void exportToPDF() {
        Intent intent = new Intent();
        intent.putExtra(StdExtras.EXTRA_ID, filmId);
        JobIntentService.enqueueWork(getApplicationContext(), PdfExportService.class, EXPORT_JOB_ID, intent);
    }

    private void initReceivers() {
        exportReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean status = intent.getBooleanExtra(PdfExportService.EXTRA_STATUS, false);
                String message = intent.getStringExtra(PdfExportService.EXTRA_STATUS_MESS);
                if(!status) {
                    if(StringUtil.isBlank(message)) message = getResources().getString(R.string.notif_pdf_export_failed);
                    Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                } else {
                    String filePath = intent.getStringExtra(PdfExportService.EXTRA_FILE_PATH);
                    Snackbar snackbar = Snackbar.make(findViewById(R.id.coordinator),
                            R.string.notif_pdf_export_completed, Snackbar.LENGTH_LONG);
                    if(filePath != null) {
                        snackbar.setAction(R.string.menu_view, v -> openFile(filePath));
                    }
                    snackbar.show();
                }
            }
        };
    }

    private void openFile(String filePath) {
        // https://stackoverflow.com/questions/38200282/android-os-fileuriexposedexception-file-storage-emulated-0-test-txt-exposed
        
        Uri selectedUri = Uri.fromFile(new File(filePath));
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(selectedUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (intent.resolveActivityInfo(getPackageManager(), 0) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(getApplicationContext(), R.string.error_cannot_open_file, Toast.LENGTH_LONG).show();
        }
    }

}
