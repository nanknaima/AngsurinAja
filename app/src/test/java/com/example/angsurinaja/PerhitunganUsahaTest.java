package com.example.angsurinaja;

import static org.junit.Assert.assertEquals;

import com.example.angsurinaja.util.PerhitunganUsaha;

import org.junit.Test;

public class PerhitunganUsahaTest {

    @Test
    public void hitungBonus_persenDariTagihan() {
        assertEquals(82500L, PerhitunganUsaha.hitungBonus(2750000L, 3.0));
    }

    @Test
    public void hitungPotongan_alpaKaliPotongan() {
        assertEquals(200000L, PerhitunganUsaha.hitungPotongan(2, 100000L));
    }

    @Test
    public void hitungGajiBersih_pokokPlusBonusKurangPotongan() {
        assertEquals(1782500L, PerhitunganUsaha.hitungGajiBersih(1800000L, 82500L, 100000L));
    }

    @Test
    public void hitungGajiBersih_tidakBolehNegatif() {
        assertEquals(0L, PerhitunganUsaha.hitungGajiBersih(100000L, 0L, 500000L));
    }

    @Test
    public void hitungLabaKotor_penjualanKurangModal() {
        assertEquals(4600000L, PerhitunganUsaha.hitungLabaKotor(22800000L, 18200000L));
    }

    @Test
    public void hitungLabaBersih_bisaRugi() {
        assertEquals(550000L, PerhitunganUsaha.hitungLabaBersih(4600000L, 650000L, 3400000L));
        assertEquals(-400000L, PerhitunganUsaha.hitungLabaBersih(100000L, 200000L, 300000L));
    }
}