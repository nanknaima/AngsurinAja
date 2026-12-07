package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class KreditFragment extends Fragment {
    private static final String ARG_STATUS = "status";
    private static final String ARG_TAB_AWAL = "tab_awal";

    public KreditFragment() {
        super(R.layout.fragment_kredit);
    }

    public static KreditFragment newInstance(String status, int tabAwal) {
        Bundle arguments = new Bundle();
        arguments.putString(ARG_STATUS, status);
        arguments.putInt(ARG_TAB_AWAL, tabAwal);
        KreditFragment fragment = new KreditFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        String status = arguments == null ? DashboardActivity.STATUS_USER : arguments.getString(ARG_STATUS);
        int tabAwal = arguments == null ? 0 : arguments.getInt(ARG_TAB_AWAL, 0);

        TabLayout tabKredit = view.findViewById(R.id.tabKredit);
        ViewPager2 pagerKredit = view.findViewById(R.id.pagerKredit);
        pagerKredit.setUserInputEnabled(false);
        pagerKredit.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                if (position == 1) {
                    return PelangganFragment.newInstance(status);
                }
                return new KatalogFragment();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        new TabLayoutMediator(tabKredit, pagerKredit, (tab, position) -> {
            tab.setText(position == 1 ? R.string.menu_pelanggan : R.string.menu_katalog);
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
