package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.util.FormatUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private static final String ARG_STATUS = "status";

    private boolean admin;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    public static HomeFragment newInstance(String status) {
        Bundle arguments = new Bundle();
        arguments.putString(ARG_STATUS, status);
        HomeFragment fragment = new HomeFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        admin = arguments != null
                && DashboardActivity.STATUS_ADMIN.equals(arguments.getString(ARG_STATUS));

        ((TextView) view.findViewById(R.id.tvInfoAkses))
                .setText(admin ? R.string.info_akses_admin : R.string.info_akses_user);
        view.findViewById(R.id.cardRingkasan).setVisibility(admin ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.cardFiturDibatasi).setVisibility(admin ? View.GONE : View.VISIBLE);

        view.findViewById(R.id.btnHomeKatalog).setOnClickListener(v -> pilihMenu(R.id.nav_kredit, 0));
        view.findViewById(R.id.btnHomePelanggan).setOnClickListener(v -> pilihMenu(R.id.nav_kredit, 1));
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

        if (admin) {
            ((TextView) view.findViewById(R.id.tvTotalPiutang))
                    .setText(FormatUtil.rupiah(store.totalPiutang()));
            ((TextView) view.findViewById(R.id.tvKas))
                    .setText(FormatUtil.rupiah(store.kasDiterimaBulan(sekarang)));
            ((TextView) view.findViewById(R.id.tvLaba))
                    .setText(FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
        }
        ((TextView) view.findViewById(R.id.tvJumlahPelanggan))
                .setText(String.valueOf(store.semuaPelanggan().size()));
        ((TextView) view.findViewById(R.id.tvDashboardDate))
                .setText(new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
        ((TextView) view.findViewById(R.id.tvDashboardBulan))
                .setText(new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
    }

    private void pilihMenu(int idMenu, int indeksTab) {
        if (requireActivity() instanceof DashboardActivity) {
            ((DashboardActivity) requireActivity()).bukaMenu(idMenu, indeksTab);
        }
    }
}
