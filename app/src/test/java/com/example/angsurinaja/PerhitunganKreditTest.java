package com.example.angsurinaja;

import static org.junit.Assert.assertEquals;

import com.example.angsurinaja.util.PerhitunganKredit;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class PerhitunganKreditTest {

    @Test
    public void hitungPokok_dikurangiUangMuka() {
        assertEquals(12000000L, PerhitunganKredit.hitungPokok(15000000L, 3000000L));
    }

    @Test
    public void hitungPokok_tidakBolehNegatif() {
        assertEquals(0L, PerhitunganKredit.hitungPokok(1000000L, 2000000L));
    }

    @Test
    public void hitungTotalKredit_bungaFlat12Bulan() {
        assertEquals(13200000L, PerhitunganKredit.hitungTotalKredit(12000000L, 10.0, 12));
    }

    @Test
    public void hitungTotalKredit_tenor6Bulan() {
        assertEquals(6360000L, PerhitunganKredit.hitungTotalKredit(6000000L, 12.0, 6));
    }

    @Test
    public void hitungCicilan_habisDibagi() {
        assertEquals(1100000L, PerhitunganKredit.hitungCicilanPerBulan(13200000L, 12));
    }

    @Test
    public void hitungCicilan_dibulatkanKeAtas() {
        assertEquals(933334L, PerhitunganKredit.hitungCicilanPerBulan(11200000L, 12));
    }

    @Test
    public void hitungSisa_normalDanTidakNegatif() {
        assertEquals(600000L, PerhitunganKredit.hitungSisa(1000000L, 400000L));
        assertEquals(0L, PerhitunganKredit.hitungSisa(1000000L, 1200000L));
    }

    @Test
    public void hitungPersenTerbayar_25Persen() {
        assertEquals(25, PerhitunganKredit.hitungPersenTerbayar(1000000L, 250000L));
    }

    @Test
    public void hitungTanggalJatuhTempo_12BulanKemudian() {
        long mulai = new GregorianCalendar(2026, Calendar.JANUARY, 15).getTimeInMillis();
        long diharapkan = new GregorianCalendar(2027, Calendar.JANUARY, 15).getTimeInMillis();
        assertEquals(diharapkan, PerhitunganKredit.hitungTanggalJatuhTempo(mulai, 12));
    }

    @Test
    public void hitungStatus_lunasLancarJatuhTempo() {
        assertEquals(PerhitunganKredit.Status.LUNAS,
                PerhitunganKredit.hitungStatus(0L, 1000L, 2000L));
        assertEquals(PerhitunganKredit.Status.LANCAR,
                PerhitunganKredit.hitungStatus(500L, 3000L, 2000L));
        assertEquals(PerhitunganKredit.Status.JATUH_TEMPO,
                PerhitunganKredit.hitungStatus(500L, 1000L, 2000L));
    }

    @Test
    public void hitungBulanBerjalan_berdasarkanTanggal() {
        long mulai = new GregorianCalendar(2026, Calendar.JANUARY, 15).getTimeInMillis();
        long belumGenap = new GregorianCalendar(2026, Calendar.MARCH, 14).getTimeInMillis();
        long genap = new GregorianCalendar(2026, Calendar.MARCH, 15).getTimeInMillis();
        long lewatTenor = new GregorianCalendar(2028, Calendar.JANUARY, 15).getTimeInMillis();

        assertEquals(1, PerhitunganKredit.hitungBulanBerjalan(mulai, belumGenap, 12));
        assertEquals(2, PerhitunganKredit.hitungBulanBerjalan(mulai, genap, 12));
        assertEquals(12, PerhitunganKredit.hitungBulanBerjalan(mulai, lewatTenor, 12));
    }

    @Test
    public void hitungTunggakanBulan_dibandingkanDenganCicilan() {
        assertEquals(2, PerhitunganKredit.hitungTunggakanBulan(1100000L, 1100000L, 3));
        assertEquals(0, PerhitunganKredit.hitungTunggakanBulan(3300000L, 1100000L, 2));
        assertEquals(0, PerhitunganKredit.hitungTunggakanBulan(0L, 0L, 3));
    }

    @Test
    public void hitungHariLewatTempo_dibulatkanKeAtas() {
        long hari = 24L * 60 * 60 * 1000;
        assertEquals(0L, PerhitunganKredit.hitungHariLewatTempo(5000L, 4000L));
        assertEquals(1L, PerhitunganKredit.hitungHariLewatTempo(1000L, 1001L));
        assertEquals(2L, PerhitunganKredit.hitungHariLewatTempo(1000L, 1000L + 2 * hari));
    }

    @Test
    public void hitungStatusTagihan_kreditCicilan() {
        assertEquals(PerhitunganKredit.StatusTagihan.LUNAS,
                PerhitunganKredit.hitungStatusTagihan(true, 0L, 3, 0L));
        assertEquals(PerhitunganKredit.StatusTagihan.LANCAR,
                PerhitunganKredit.hitungStatusTagihan(true, 500L, 0, 0L));
        assertEquals(PerhitunganKredit.StatusTagihan.BELUM_BAYAR,
                PerhitunganKredit.hitungStatusTagihan(true, 500L, 1, 0L));
        assertEquals(PerhitunganKredit.StatusTagihan.MACET,
                PerhitunganKredit.hitungStatusTagihan(true, 500L, 2, 0L));
        assertEquals(PerhitunganKredit.StatusTagihan.MACET,
                PerhitunganKredit.hitungStatusTagihan(true, 500L, 5, 0L));
    }

    @Test
    public void hitungStatusTagihan_sembako() {
        assertEquals(PerhitunganKredit.StatusTagihan.LANCAR,
                PerhitunganKredit.hitungStatusTagihan(false, 500L, 0, 0L));
        assertEquals(PerhitunganKredit.StatusTagihan.BELUM_BAYAR,
                PerhitunganKredit.hitungStatusTagihan(false, 500L, 0, 10L));
        assertEquals(PerhitunganKredit.StatusTagihan.BELUM_BAYAR,
                PerhitunganKredit.hitungStatusTagihan(false, 500L, 0, 30L));
        assertEquals(PerhitunganKredit.StatusTagihan.MACET,
                PerhitunganKredit.hitungStatusTagihan(false, 500L, 0, 31L));
    }
}