package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.util.FormatUtil;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btnHomeKatalog).setOnClickListener(v -> pilihMenu(R.id.nav_katalog));
        view.findViewById(R.id.btnHomePelanggan).setOnClickListener(v -> pilihMenu(R.id.nav_pelanggan));
        perbaruiDashboard(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            perbaruiDashboard(getView());
        }
    }

    private void perbaruiDashboard(View view) {
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();

        ((TextView) view.findViewById(R.id.tvTotalPiutang))
                .setText(FormatUtil.rupiah(store.totalPiutang()));
        ((TextView) view.findViewById(R.id.tvKas))
                .setText(FormatUtil.rupiah(store.kasDiterimaBulan(sekarang)));
        ((TextView) view.findViewById(R.id.tvLaba))
                .setText(FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
        ((TextView) view.findViewById(R.id.tvJumlahPelanggan))
                .setText(String.valueOf(store.semuaPelanggan().size()));
        ((TextView) view.findViewById(R.id.tvDashboardDate))
                .setText(new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
        ((TextView) view.findViewById(R.id.tvDashboardBulan))
                .setText(new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
    }

    private void pilihMenu(int menuId) {
        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(menuId);
    }
}
