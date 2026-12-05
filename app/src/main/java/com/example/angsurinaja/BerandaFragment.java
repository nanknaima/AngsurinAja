package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.util.FormatUtil;

public class BerandaFragment extends Fragment {

    public BerandaFragment() {
        super(R.layout.fragment_tab);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView tvJudul = view.findViewById(R.id.tvJudulTab);
        TextView tvIsi = view.findViewById(R.id.tvIsiTab);
        tvJudul.setText(R.string.menu_beranda);

        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();

        tvIsi.setText(
                "Total piutang\n" + FormatUtil.rupiah(store.totalPiutang())
                        + "\n\nKas diterima bulan ini\n" + FormatUtil.rupiah(store.kasDiterimaBulan(sekarang))
                        + "\n\nLaba bersih bulan ini\n" + FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
    }
}