package com.example.angsurinaja;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.angsurinaja.util.PeriodeUtil;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class PeriodeUtilTest {

    @Test
    public void dalamBulan_dalamDanLuarBulan() {
        long acuan = new GregorianCalendar(2026, Calendar.JANUARY, 15).getTimeInMillis();
        long akhirJanuari = new GregorianCalendar(2026, Calendar.JANUARY, 31, 23, 59).getTimeInMillis();
        long awalFebruari = new GregorianCalendar(2026, Calendar.FEBRUARY, 1).getTimeInMillis();

        assertTrue(PeriodeUtil.dalamBulan(akhirJanuari, acuan));
        assertFalse(PeriodeUtil.dalamBulan(awalFebruari, acuan));
    }

    @Test
    public void awalBulan_kembaliKeTanggalSatu() {
        long tengahMaret = new GregorianCalendar(2026, Calendar.MARCH, 14, 10, 30).getTimeInMillis();
        long diharapkan = new GregorianCalendar(2026, Calendar.MARCH, 1).getTimeInMillis();
        assertEquals(diharapkan, PeriodeUtil.awalBulan(tengahMaret));
    }

    @Test
    public void awalBulanSebelumnya_lintasTahun() {
        long acuan = new GregorianCalendar(2026, Calendar.JANUARY, 15).getTimeInMillis();
        long diharapkan = new GregorianCalendar(2025, Calendar.DECEMBER, 1).getTimeInMillis();
        assertEquals(diharapkan, PeriodeUtil.awalBulanSebelumnya(acuan));
    }
}