package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.AkunPengguna;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.util.HakAkses;

public class KreditSayaFragment extends Fragment {
    private LinearLayout containerKreditSaya;

    public KreditSayaFragment() {
        super(R.layout.fragment_kredit_saya);
    }

    public static KreditSayaFragment newInstance(Peran peran, String username) {
        KreditSayaFragment fragment = new KreditSayaFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        containerKreditSaya = view.findViewById(R.id.containerKreditSaya);
        tampilkan();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (containerKreditSaya != null) tampilkan();
    }

    private void tampilkan() {
        Peran peran = ArgumenPengguna.peran(getArguments());
        AkunPengguna akun = DataStore.getInstance().cariAkun(ArgumenPengguna.username(getArguments()));
        if (!HakAkses.boleh(peran, HakAkses.Izin.LIHAT_KREDIT_SAYA) || akun == null) {
            containerKreditSaya.removeAllViews();
            return;
        }
        TampilanKredit.isiRingkasanPelanggan(containerKreditSaya, akun.getIdTerkait(), true);
    }
}
