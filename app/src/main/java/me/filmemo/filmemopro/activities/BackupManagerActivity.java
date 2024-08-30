package me.filmemo.filmemopro.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.model.BackupListViewModel;
import me.filmemo.filmemopro.service.BackupCreateWorker;
import me.filmemo.filmemopro.service.BackupExternalFileImportWorker;
import me.filmemo.filmemopro.service.BackupRestoreWorker;
import me.filmemo.filmemopro.service.BaseWorker;
import me.filmemo.filmemopro.view.BackupListRecyclerAdapter;

public class BackupManagerActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private BackupListViewModel viewModel;
    private BackupListRecyclerAdapter recyclerViewAdapter;
    private ImageView background;
    private RecyclerView recyclerView;
    private ActivityResultLauncher<String[]> importFileLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getLayoutInflater().inflate(R.layout.content_backup_manager, getContentFrame());

        background = findViewById(R.id.background);

        recyclerView = findViewById(R.id.backupList);
        recyclerViewAdapter = new BackupListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(BackupListViewModel.class);
        viewModel.getFileList().observe(BackupManagerActivity.this, files -> {
            recyclerViewAdapter.setList(files);
            toggleContentView(!files.isEmpty());
        });
        //viewModel.reloadFiles();

        importFileLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        processSelectedExternalFile(uri);
                    }
                });

        testAndPickStorageDir(new StoragePickedCallback() {
            @Override
            public void call() {
                viewModel.reloadFiles();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_backup);
    }

//    @Override
//    protected void onDestroy() {
//        LocalBroadcastManager.getInstance(this).unregisterReceiver(backupReceiver);
//        super.onDestroy();
//    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.backup_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_new_backup) {
            confirmNewBackup();
            return true;
        }
        if (itemId == R.id.action_flush_backups) {
            confirmFlushBackups();
            return true;
        }
        if (itemId == R.id.action_import_backup) {
            showExternalFilePicker();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        DocumentFile tag = (DocumentFile) v.getTag();
        if (tag != null) {
            confirmImport(tag);
        }
    }

    public void showPopup(View v) {
        DocumentFile tag = (DocumentFile) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.restore) {
                confirmImport(tag);
                return true;
            }
            if (itemId == R.id.send) {
                shareFile(tag);
                return true;
            }
            if (itemId == R.id.remove) {
                confirmRemoveBackup(tag);
                return true;
            }
//            if(itemId == R.id.show_folder) {
//                showInFolder();
//                return true;
//            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_backup_list_item, popup.getMenu());
        popup.show();
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    private void showExternalFilePicker() {
        testAndPickStorageDir(new StoragePickedCallback() {
            @Override
            public void call() {
                String[] mime = {"application/zip"};
                importFileLauncher.launch(mime);
            }
        });
    }

    private void confirmImport(DocumentFile file) {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this, R.style.CustomMaterialInfoDialog)
                .setTitle(resources.getString(R.string.dlg_restore_backup))
                .setMessage(resources.getString(R.string.dlg_restore_backup_msg))
                .setIcon(R.drawable.mat_info_24dp)
                .setPositiveButton(android.R.string.ok, (dialog, whichButton) -> {
                    restoreBackup(file);
                    Toast.makeText(this, getResources()
                                    .getString(R.string.bp_import_service_start_message), Toast.LENGTH_SHORT)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void confirmNewBackup() {
        testAndPickStorageDir(new StoragePickedCallback() {
            @Override
            public void call() {
                showConfirmBackupDialog();
            }
        });
    }

    private void showConfirmBackupDialog() {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this, R.style.CustomMaterialInfoDialog)
                .setTitle(resources.getString(R.string.dlg_new_backup))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_info_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                    createBackup();
                    Toast.makeText(this, getResources()
                                    .getString(R.string.bp_service_start_message), Toast.LENGTH_SHORT)
                            .show();
                })
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void confirmFlushBackups() {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this)
                .setTitle(resources.getString(R.string.dlg_flush_backups))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_warning_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> flushBackups())
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void confirmRemoveBackup(DocumentFile file) {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this)
                .setTitle(resources.getString(R.string.dlg_remove_file))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_warning_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> removeFile(file))
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void flushBackups() {
        try {
            getStorageManager().deleteResource(getStorageManager().getBackupDir());
            viewModel.flushFileList();
//            toggleFileListView(false);
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(), R.string.error_rm_file_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void removeFile(DocumentFile file) {
        try {
            file.delete();
            viewModel.removeFile(file);
            Toast.makeText(getApplicationContext(), R.string.mess_file_removed, Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(), R.string.error_rm_file_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Triggers "Share" intent for file.
     *
     * @param file Backup file
     */
    private void shareFile(DocumentFile file) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        if (file.exists()) {
            intent.setType(file.getType());
            intent.putExtra(Intent.EXTRA_STREAM, file.getUri());
            try {
                startActivity(Intent.createChooser(intent, getResources().getString(R.string.chooser_send_file)));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(BackupManagerActivity.this, getResources().getString(R.string.error_no_matching_apps), Toast.LENGTH_SHORT)
                        .show();
            }
        }
    }

//    private void showInFolder() {
//        Uri selectedUri = Uri.fromFile(new File(StorageUtil.getBackupDirPath()));
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(selectedUri, "resource/folder");
//        intent.putExtra("org.openintents.extra.ABSOLUTE_PATH", StorageUtil.getBackupDirPath());
//
//        if (intent.resolveActivityInfo(getPackageManager(), 0) != null) {
//            startActivity(intent);
//        } else {
//            intent.setDataAndType(selectedUri, "application/zip");
//            if (intent.resolveActivityInfo(getPackageManager(), 0) != null) {
//                startActivity(intent);
//            } else {
//                Toast.makeText(getApplicationContext(), R.string.error_file_explorer_not_found, Toast.LENGTH_LONG).show();
//            }
//        }
//    }

    /**
     * Restore data from local backup file.
     *
     * @param file File
     */
    private void restoreBackup(DocumentFile file) {
        final Context applicationContext = getApplicationContext();
        WorkManager workerManager = WorkManager.getInstance(applicationContext);
        OneTimeWorkRequest.Builder builder = new OneTimeWorkRequest.Builder(BackupRestoreWorker.class);
        Data.Builder dataBuilder = new Data.Builder();
        dataBuilder.putString(BaseWorker.DATA_FILE_URI, file.getUri().toString());
        builder.setInputData(dataBuilder.build());
        OneTimeWorkRequest request = builder.build();

        workerManager.getWorkInfoByIdLiveData(request.getId())
                .observe(this, workInfo -> {
                    String message = null;
                    if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                        message = getResources().getString(R.string.notif_restore_completed);
                    } else if (workInfo.getState() == WorkInfo.State.FAILED) {
                        message = workInfo.getOutputData().getString(BaseWorker.DATA_ERROR_MESSAGE);
                    }
                    if(message != null)
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                });

        workerManager.enqueue(request);
    }

    /**
     * Create new data backup
     */
    private void createBackup() {
        final Context applicationContext = getApplicationContext();
        WorkManager workerManager = WorkManager.getInstance(applicationContext);
        OneTimeWorkRequest.Builder builder = new OneTimeWorkRequest.Builder(BackupCreateWorker.class);
        OneTimeWorkRequest request = builder.build();

        workerManager.getWorkInfoByIdLiveData(request.getId())
                .observe(this, workInfo -> {
                    String message = null;
                    if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                        viewModel.reloadFiles();
                        message = getResources().getString(R.string.notif_backup_completed);
                    } else if (workInfo.getState() == WorkInfo.State.FAILED) {
                        message = workInfo.getOutputData().getString(BaseWorker.DATA_ERROR_MESSAGE);
                    }
                    if(message != null)
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                });

        workerManager.enqueue(request);
    }

    /**
     * Import external file using background process.
     *
     * @param uri External file URI
     */
    private void processSelectedExternalFile(Uri uri) {
        final Context applicationContext = getApplicationContext();
        WorkManager workerManager = WorkManager.getInstance(applicationContext);
        //DocumentFile.fromTreeUri(applicationContext, uri);
        OneTimeWorkRequest.Builder builder = new OneTimeWorkRequest.Builder(BackupExternalFileImportWorker.class);
        Data.Builder dataBuilder = new Data.Builder();
        dataBuilder.putString(BaseWorker.DATA_FILE_URI, uri.toString());
        builder.setInputData(dataBuilder.build());
        OneTimeWorkRequest request = builder.build();

        workerManager.getWorkInfoByIdLiveData(request.getId())
                .observe(this, workInfo -> {
                    if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                        viewModel.reloadFiles();
                        Toast.makeText(getApplicationContext(), R.string.notif_restore_completed, Toast.LENGTH_SHORT)
                                .show();
                    } else if (workInfo.getState() == WorkInfo.State.FAILED) {
                        viewModel.reloadFiles();
                        Toast.makeText(
                                getApplicationContext(),
                                workInfo.getOutputData().getString(BaseWorker.DATA_ERROR_MESSAGE),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

        workerManager.enqueue(request);
        Toast.makeText(this, getResources()
                        .getString(R.string.bp_import_service_start_message), Toast.LENGTH_SHORT)
                .show();
    }

}
