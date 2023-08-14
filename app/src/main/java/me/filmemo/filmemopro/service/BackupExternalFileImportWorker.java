package me.filmemo.filmemopro.service;
/*
 * Created by Taras Kortunov on 12.08.2023.
 */

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.work.WorkerParameters;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class BackupExternalFileImportWorker extends BackupRestoreWorker {

    public BackupExternalFileImportWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @Override
    public void handleWork() throws Exception {
        Uri uri = Uri.parse(getInputData().getString(DATA_FILE_URI));
        DocumentFile importedFile = DocumentFile.fromSingleUri(getApplicationContext(), uri);
        if (importedFile != null && importedFile.exists()) {
            DocumentFile backupDir = getStorageManager().getBackupDir();
            DocumentFile copiedFile = backupDir.createFile(importedFile.getType(), importedFile.getName());
            if (copiedFile != null) {
                try (InputStream inputStream = getApplicationContext().getContentResolver()
                        .openInputStream(importedFile.getUri());
                     OutputStream outputStream = getApplicationContext().getContentResolver()
                             .openOutputStream(copiedFile.getUri())) {

                    if (inputStream != null && outputStream != null) {
                        byte[] buffer = new byte[16384];
                        int bytesRead;
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                    } else {
                        throw new IOException("Failed to create streams");
                    }
                }
                restoreFromFile(copiedFile);
            } else {
                throw new Exception("Failed to create destination file");
            }
        } else {
            throw new FileNotFoundException("Source file not found");
        }
    }
}
