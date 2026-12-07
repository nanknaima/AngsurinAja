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

public class ManajemenFragment extends Fragment {
    private static final String ARG_STATUS = "status";

    public ManajemenFragment() {
        super(R.layout.fragment_manajemen);
    }

    public static ManajemenFragment newInstance(String status) {
        Bundle arguments = new Bundle();
        arguments.putString(ARG_STATUS, status);
        ManajemenFragment fragment = new ManajemenFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        String status = arguments == null ? null : arguments.getString(ARG_STATUS);
        boolean admin = DashboardActivity.STATUS_ADMIN.equals(status);

        view.findViewById(R.id.layoutTerkunci).setVisibility(admin ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.layoutManajemen).setVisibility(admin ? View.VISIBLE : View.GONE);
        if (!admin) {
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
                return new UsahaFragment();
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
