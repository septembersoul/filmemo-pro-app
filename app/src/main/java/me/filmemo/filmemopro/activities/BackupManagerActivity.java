package me.filmemo.filmemopro.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.JobIntentService;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.model.BackupListViewModel;
import me.filmemo.filmemopro.service.AbstractBackupService;
import me.filmemo.filmemopro.service.BackupRestoreService;
import me.filmemo.filmemopro.service.BackupService;
import me.filmemo.filmemopro.util.StorageUtil;
import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.view.BackupListRecyclerAdapter;

public class BackupManagerActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private static final int BP_JOB_ID = 6666;
    private static final int BP_IMPORT_JOB_ID = 6667;
    private BackupListViewModel viewModel;
    private BackupListRecyclerAdapter recyclerViewAdapter;
    private ImageView background;

    private BroadcastReceiver backupReceiver;
    private BroadcastReceiver importReceiver;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getLayoutInflater().inflate(R.layout.content_backup_manager, getContentFrame());

        initReceivers();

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
        viewModel.reloadFiles();

        IntentFilter filter = new IntentFilter(BackupService.BROADCAST_ACTION);
        LocalBroadcastManager.getInstance(this).registerReceiver(backupReceiver, filter);

        IntentFilter filter2 = new IntentFilter(BackupRestoreService.BROADCAST_ACTION);
        LocalBroadcastManager.getInstance(this).registerReceiver(importReceiver, filter2);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_backup);
    }

    @Override
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(backupReceiver);
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.backup_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_new_backup:
                confirmNewBackup();
                return true;
            case R.id.action_flush_backups:
                confirmFlushBackups();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onClick(View v) {
        File tag = (File) v.getTag();
        if(tag != null) {
            confirmImport(tag);
        }
    }

    public void showPopup(View v) {
        File tag = (File) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case R.id.restore:
                    confirmImport(tag);
                    return true;
                case R.id.send:
                    shareFile(tag);
                    return true;
                case R.id.remove:
                    confirmRemoveBackup(tag);
                    return true;
                case R.id.show_folder:
                    showInFolder();
                    return true;
                default:
                    return false;
            }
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

    private void confirmImport(File file) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_restore_backup))
                .setMessage(resources.getString(R.string.dlg_restore_backup_msg))
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton(android.R.string.ok, (dialog, whichButton) -> {
                    Intent intent = new Intent();
                    intent.putExtra(AbstractBackupService.EXTRA_BACKUP_FILE_PATH, file.getAbsolutePath());
                    JobIntentService.enqueueWork(getApplicationContext(), BackupRestoreService.class, BP_IMPORT_JOB_ID, intent);
                    Toast.makeText(this, getResources()
                            .getString(R.string.bp_import_service_start_message), Toast.LENGTH_SHORT)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void confirmNewBackup() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        startActivityForResult(intent, 123);

//        Resources resources = getResources();
//        new AlertDialog.Builder(this)
//                .setTitle(resources.getString(R.string.dlg_new_backup))
////                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
//                .setIcon(android.R.drawable.ic_dialog_info)
//                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
//                    JobIntentService.enqueueWork(getApplicationContext(), BackupService.class, BP_JOB_ID, new Intent());
//                    Toast.makeText(this, getResources()
//                            .getString(R.string.bp_service_start_message), Toast.LENGTH_SHORT)
//                            .show();
//                })
//                .setNegativeButton(android.R.string.no, null).show();
    }

    private void confirmFlushBackups() {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_flush_backups))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> flushBackups())
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void confirmRemoveBackup(File file) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_remove_file))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> removeFile(file))
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void flushBackups() {
        try {
            StorageUtil.deleteDirectory(
                    new File(StorageUtil.getBackupDirPath())
            );
            viewModel.flushFileList();
//            toggleFileListView(false);
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(), R.string.error_rm_file_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void removeFile(File file) {
        try {
            file.delete();
            viewModel.removeFile(file);
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(), R.string.error_rm_file_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Triggers "Share" intent for file.
     *
     * @param file Backup file
     */
    private void shareFile(File file) {
        Intent inetnt = new Intent(Intent.ACTION_SEND);
        if(file.exists()) {
            inetnt.setType("application/zip");
            inetnt.putExtra(
                    Intent.EXTRA_STREAM,
                    FileProvider.getUriForFile(this, "me.filmemo.filmemopro.fileprovider", file)
            );
//            startActivity(Intent.createChooser(
//                    inetnt,
//                    getResources().getString(R.string.dlg_title_send_file))
//            );
            startActivity(inetnt);
        }
    }

    private void showInFolder() {
        Uri selectedUri = Uri.fromFile(new File(StorageUtil.getBackupDirPath()));
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(selectedUri, "resource/folder");
        intent.putExtra("org.openintents.extra.ABSOLUTE_PATH", StorageUtil.getBackupDirPath());

        if (intent.resolveActivityInfo(getPackageManager(), 0) != null)
        {
            startActivity(intent);
        } else {
            intent.setDataAndType(selectedUri, "application/zip");
            if (intent.resolveActivityInfo(getPackageManager(), 0) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(getApplicationContext(), R.string.error_file_explorer_not_found, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void initReceivers() {
        backupReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean status = intent.getBooleanExtra(AbstractBackupService.EXTRA_BACKUP_STATUS, false);
                String message = intent.getStringExtra(AbstractBackupService.EXTRA_BACKUP_STATUS_MESS);
                if(!status) {
                    if(StringUtil.isBlank(message)) message = getResources().getString(R.string.notif_backup_failed);
                    Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                } else {
                    viewModel.reloadFiles();
                }
            }
        };

        importReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean status = intent.getBooleanExtra(AbstractBackupService.EXTRA_BACKUP_STATUS, false);
                String message = intent.getStringExtra(AbstractBackupService.EXTRA_BACKUP_STATUS_MESS);
                if(!status) {
                    if(StringUtil.isBlank(message)) message = getResources().getString(R.string.notif_restore_failed);
                } else {
                    message = getResources().getString(R.string.notif_restore_completed);
                }
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
            }
        };
    }

}
