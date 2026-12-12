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

public class ManajemenFragment extends Fragment {

    public ManajemenFragment() {
        super(R.layout.fragment_manajemen);
    }

    public static ManajemenFragment newInstance(Peran peran, String username) {
        ManajemenFragment fragment = new ManajemenFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Peran peran = ArgumenPengguna.peran(getArguments());
        String username = ArgumenPengguna.username(getArguments());
        boolean bolehAkses = HakAkses.boleh(peran, HakAkses.Izin.AKSES_MANAJEMEN);

        view.findViewById(R.id.layoutTerkunci).setVisibility(bolehAkses ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.layoutManajemen).setVisibility(bolehAkses ? View.VISIBLE : View.GONE);
        if (!bolehAkses) {
            return;
        }

        TabLayout tabManajemen = view.findViewById(R.id.tabManajemen);
        ViewPager2 pagerManajemen = view.findViewById(R.id.pagerManajemen);
        pagerManajemen.setUserInputEnabled(false);
        pagerManajemen.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                if (position == 1) {
                    return new KaryawanFragment();
                }
                return UsahaFragment.newInstance(peran, username);
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        new TabLayoutMediator(tabManajemen, pagerManajemen, (tab, position) -> {
            tab.setText(position == 1 ? R.string.menu_karyawan : R.string.menu_usaha);
        }).attach();
    }
}
