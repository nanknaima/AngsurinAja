package com.example.angsurinaja.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatUtil {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    // 1375000 -> "Rp 1.375.000"
    public static String rupiah(long nilai) {
        return String.format(INDONESIA, "Rp %,d", nilai);
    }

    // milidetik -> "27 Nov 2026"
    public static String tanggal(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy", INDONESIA);
        return format.format(new Date(millis));
    }
}