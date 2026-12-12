package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.util.HakAkses;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class KreditFragment extends Fragment {
    private static final String ARG_TAB_AWAL = "tab_awal";

    public KreditFragment() {
        super(R.layout.fragment_kredit);
    }

    public static KreditFragment newInstance(Peran peran, String username, int tabAwal) {
        Bundle arguments = ArgumenPengguna.buat(peran, username);
        arguments.putInt(ARG_TAB_AWAL, tabAwal);
        KreditFragment fragment = new KreditFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        Peran peran = ArgumenPengguna.peran(arguments);
        String username = ArgumenPengguna.username(arguments);
        int tabAwal = arguments == null ? 0 : arguments.getInt(ARG_TAB_AWAL, 0);
        boolean kreditSaya = HakAkses.boleh(peran, HakAkses.Izin.LIHAT_KREDIT_SAYA);

        TabLayout tabKredit = view.findViewById(R.id.tabKredit);
        ViewPager2 pagerKredit = view.findViewById(R.id.pagerKredit);
        pagerKredit.setUserInputEnabled(false);
        pagerKredit.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                if (position == 1) {
                    return kreditSaya
                            ? KreditSayaFragment.newInstance(peran, username)
                            : PelangganFragment.newInstance(peran, username);
                }
                return KatalogFragment.newInstance(peran, username);
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        new TabLayoutMediator(tabKredit, pagerKredit, (tab, position) -> {
            if (position == 0) {
                tab.setText(R.string.menu_katalog);
            } else {
                tab.setText(kreditSaya ? R.string.menu_kredit_saya : R.string.menu_pelanggan);
            }
        }).attach();

        if (tabAwal > 0) {
            pagerKredit.setCurrentItem(tabAwal, false);
        }
        pagerKredit.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (getArguments() != null) {
                    getArguments().putInt(ARG_TAB_AWAL, position);
                }
            }
        });
    }
}
