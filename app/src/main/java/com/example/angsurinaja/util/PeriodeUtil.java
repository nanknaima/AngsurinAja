
package com.example.angsurinaja.util;

import java.util.Calendar;

public class PeriodeUtil {

    // Tanggal 1 pukul 00:00 pada bulan dari 'millis'
    public static long awalBulan(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long awalBulanSebelumnya(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(awalBulan(millis));
        c.add(Calendar.MONTH, -1);
        return c.getTimeInMillis();
    }

    public static long awalBulanBerikutnya(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(awalBulan(millis));
        c.add(Calendar.MONTH, 1);
        return c.getTimeInMillis();
    }

    // Apakah 'millis' jatuh di bulan yang sama dengan 'acuanBulanMillis'?
    public static boolean dalamBulan(long millis, long acuanBulanMillis) {
        return millis >= awalBulan(acuanBulanMillis)
                && millis < awalBulanBerikutnya(acuanBulanMillis);
    }
}