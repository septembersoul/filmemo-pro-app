package me.filmemo.filmemopro.activities;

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

import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.exception.StorageException;
import me.filmemo.filmemopro.model.AbstractFileListViewModel;
import me.filmemo.filmemopro.model.ExportFileListViewModel;
import me.filmemo.filmemopro.util.StorageManager;
import me.filmemo.filmemopro.view.BackupListRecyclerAdapter;

public class ExportManagerActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private AbstractFileListViewModel viewModel;
    private BackupListRecyclerAdapter recyclerViewAdapter;
    private ImageView background;

    private RecyclerView recyclerView;

    private StorageManager storageManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getLayoutInflater().inflate(R.layout.content_export_manager, getContentFrame());

        background = findViewById(R.id.background);

        recyclerView = findViewById(R.id.fileList);
        recyclerViewAdapter = new BackupListRecyclerAdapter(new ArrayList<>(), this);
        recyclerViewAdapter.setUseDateAsTitle(false);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(ExportFileListViewModel.class);
        viewModel.getFileList().observe(ExportManagerActivity.this, files -> {
            recyclerViewAdapter.setList(files);
            toggleContentView(!files.isEmpty());
        });
//        viewModel.reloadFiles();

        storageManager = new StorageManager(getApplicationContext());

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
        getNavigationView().setCheckedItem(R.id.nav_export);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_export_manager, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_flush_files) {
            confirmFlushFiles();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        DocumentFile tag = (DocumentFile) v.getTag();
        if(tag != null) {
            openFile(tag);
        }
    }

    public void showPopup(View v) {
        DocumentFile tag = (DocumentFile) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if(itemId == R.id.view) {
                openFile(tag);
                return true;
            }
            if(itemId == R.id.send) {
                shareFile(tag);
                return true;
            }
            if(itemId == R.id.remove) {
                confirmRemoveFile(tag);
                return true;
            }
            if(itemId == R.id.show_folder) {
                showInFolder();
                return true;
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_export_list_item, popup.getMenu());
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

    private void confirmFlushFiles() {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this)
                .setTitle(resources.getString(R.string.dlg_remove_all_files))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_warning_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> flushFiles())
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void confirmRemoveFile(DocumentFile file) {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this)
                .setTitle(resources.getString(R.string.dlg_remove_file))
//                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_warning_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> removeFile(file))
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void flushFiles() {
        try {
            storageManager.deleteResource(storageManager.getExportDir());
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
//        Uri selectedUri = FileProvider.getUriForFile(this, me.filmemo.filmemopro.FileProvider.AUTHORITY, file);
        Uri selectedUri = file.getUri();
        if(file.exists()) {
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, selectedUri);
            try {
                startActivity(Intent.createChooser(intent, getResources().getString(R.string.chooser_send_file)));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(ExportManagerActivity.this, getResources().getString(R.string.error_no_matching_apps), Toast.LENGTH_SHORT)
                        .show();
            }
        }
    }

//    private void showInFolder() {
//        Uri selectedUri = Uri.fromFile(new File(StorageUtil.getExportDirPath()));
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(selectedUri, "resource/folder");
//        intent.putExtra("org.openintents.extra.ABSOLUTE_PATH", StorageUtil.getExportDirPath());
//
//        if (intent.resolveActivityInfo(getPackageManager(), 0) != null)
//        {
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

    private void showInFolder() {
        try {
            Uri selectedUri = storageManager.getExportDir().getUri();
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setDataAndType(selectedUri, "*/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        intent.putExtra("org.openintents.extra.ABSOLUTE_PATH", StorageUtil.getExportDirPath());

            startActivity(Intent.createChooser(intent, getResources().getString(R.string.chooser_open_file)));
//            if (intent.resolveActivity(getPackageManager()) != null)
//            {
//                startActivity(intent);
//            } else {
//                intent.setDataAndType(selectedUri, "application/zip");
//                if (intent.resolveActivity(getPackageManager()) != null) {
//                    startActivity(intent);
//                } else {
//                    Toast.makeText(getApplicationContext(), R.string.error_file_explorer_not_found, Toast.LENGTH_LONG).show();
//                }
//            }
        } catch (StorageException ex) {
            Toast.makeText(getApplicationContext(), R.string.error_storage_dir_undefined, Toast.LENGTH_LONG).show();
        }
    }

    private void openFile(DocumentFile file) {
//        Uri selectedUri = FileProvider.getUriForFile(this, me.filmemo.filmemopro.FileProvider.AUTHORITY, file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(file.getUri(), file.getType());
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivity(intent);
//        } else {
//            Toast.makeText(getApplicationContext(), R.string.error_cannot_open_file, Toast.LENGTH_LONG).show();
//        }

        try {
            startActivity(Intent.createChooser(intent, getResources().getString(R.string.chooser_open_file)));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(ExportManagerActivity.this, getResources().getString(R.string.error_no_matching_apps), Toast.LENGTH_SHORT)
                    .show();
        }
    }

}
