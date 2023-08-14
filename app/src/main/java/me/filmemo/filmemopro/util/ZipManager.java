package me.filmemo.filmemopro.util;

import android.content.Context;

import androidx.documentfile.provider.DocumentFile;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;


public class ZipManager {

//    public static void zip(String[] files, String zipFile) throws IOException {
//        try(ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)))) {
//            int BUFFER_SIZE = 6 * 1024;
//            byte[] data = new byte[BUFFER_SIZE];
//            for (String file : files) {
//                FileInputStream fi = new FileInputStream(file);
//                try (BufferedInputStream origin = new BufferedInputStream(fi, BUFFER_SIZE)) {
//                    ZipEntry entry = new ZipEntry(file.substring(file.lastIndexOf("/") + 1));
//                    out.putNextEntry(entry);
//                    int count;
//                    while ((count = origin.read(data, 0, BUFFER_SIZE)) != -1) {
//                        out.write(data, 0, count);
//                    }
//                }
//            }
//        }
//    }

    public static void zip(Context context, DocumentFile[] files, DocumentFile directory, String zipName)
            throws IOException {
        DocumentFile zipFile = directory.createFile("application/zip", zipName);
        if (zipFile != null) {
            try (ZipOutputStream out = new ZipOutputStream(
                    new BufferedOutputStream(context.getContentResolver().openOutputStream(zipFile.getUri())))) {
                int BUFFER_SIZE = 6 * 1024;
                byte[] data = new byte[BUFFER_SIZE];
                for (DocumentFile file : files) {
//                    FileInputStream fi = new FileInputStream(files[i]);
                    try (InputStream fi = context.getContentResolver().openInputStream(file.getUri())) {
                        try (BufferedInputStream origin = new BufferedInputStream(fi, BUFFER_SIZE)) {
                            ZipEntry entry = new ZipEntry(file.getName());
                            out.putNextEntry(entry);
                            int count;
                            while ((count = origin.read(data, 0, BUFFER_SIZE)) != -1) {
                                out.write(data, 0, count);
                            }
                        }
                    }
                }
            }
        } else {
            throw new IOException("Failed to create zip file");
        }
    }

    public static void unzip(Context context, DocumentFile zipFile, DocumentFile dir) throws IOException {
        try (ZipInputStream zin = new ZipInputStream(context.getContentResolver().openInputStream(zipFile.getUri()))) {
            ZipEntry ze;
            while ((ze = zin.getNextEntry()) != null) {
                if (ze.isDirectory()) {
                    dir.createDirectory(ze.getName());
                } else {
                    DocumentFile file = dir.createFile("application/octet-stream", ze.getName());
                    if(file != null) {
                        try (OutputStream fout = context.getContentResolver().openOutputStream(file.getUri())) {
                            //too slow
//                            for (int c = zin.read(); c != -1; c = zin.read()) {
//                                fout.write(c);
//                            }
                            byte[] buffer = new byte[16384];
                            int bytesRead;
                            while ((bytesRead = zin.read(buffer)) != -1) {
                                fout.write(buffer, 0, bytesRead);
                            }
                            zin.closeEntry();
                        }
                    } else {
                        throw new IOException("Failed to create file: " + ze.getName());
                    }
                }
            }
        }
    }
}
