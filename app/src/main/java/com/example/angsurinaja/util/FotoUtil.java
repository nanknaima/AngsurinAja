package com.example.angsurinaja.util;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class FotoUtil {

    private FotoUtil() { }

    public static String salinKeInternal(Context context, Uri sumber, String awalanNama) {
        File folder = new File(context.getFilesDir(), "foto");
        if (!folder.exists() && !folder.mkdirs()) return null;
        File tujuan = new File(folder, awalanNama + "_" + System.currentTimeMillis() + ".jpg");
        try (InputStream masuk = context.getContentResolver().openInputStream(sumber);
             OutputStream keluar = new FileOutputStream(tujuan)) {
            if (masuk == null) return null;
            byte[] penampung = new byte[8192];
            int dibaca;
            while ((dibaca = masuk.read(penampung)) > 0) {
                keluar.write(penampung, 0, dibaca);
            }
            return tujuan.getAbsolutePath();
        } catch (IOException | SecurityException e) {
            return null;
        }
    }
}
