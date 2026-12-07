package com.example.angsurinaja;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.angsurinaja.data.DataStore;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "extra_username";
    public static final String EXTRA_STATUS = "extra_status";
    public static final String STATUS_ADMIN = "Admin";
    public static final String STATUS_USER = "User";

    private BottomNavigationView bottomNav;
    private String status;
    private int tabAwalKredit = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        View header = findViewById(R.id.headerDashboard);
        int paddingAtasHeader = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            header.setPadding(header.getPaddingLeft(), paddingAtasHeader + systemBars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            return WindowInsetsCompat.CONSUMED;
        });

        DataStore.getInstance().isiDataContohJikaKosong();

        status = getIntent().getStringExtra(EXTRA_STATUS);
        if (!STATUS_ADMIN.equals(status)) {
            status = STATUS_USER;
        }
        tampilkanHeader(getIntent().getStringExtra(EXTRA_USERNAME));

        findViewById(R.id.btnLogout).setOnClickListener(v -> konfirmasiLogout());

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_beranda) {
                fragment = HomeFragment.newInstance(status);
            } else if (id == R.id.nav_kredit) {
                fragment = KreditFragment.newInstance(status, tabAwalKredit);
            } else if (id == R.id.nav_manajemen) {
                fragment = ManajemenFragment.newInstance(status);
            } else {
                return false;
            }
            tabAwalKredit = 0;
            FragmentManager manager = getSupportFragmentManager();
            manager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            manager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_beranda);
        }
    }

    public void bukaMenu(int idMenu) {
        bukaMenu(idMenu, 0);
    }

    public void bukaMenu(int idMenu, int indeksTab) {
        tabAwalKredit = indeksTab;
        bottomNav.setSelectedItemId(idMenu);
    }

    private void tampilkanHeader(String username) {
        String nama = username == null ? "" : username.trim();
        if (nama.isEmpty()) {
            nama = getString(R.string.nama_pengguna_bawaan);
        } else {
            nama = nama.substring(0, 1).toUpperCase(Locale.ROOT) + nama.substring(1);
        }
        ((TextView) findViewById(R.id.tvNamaPengguna)).setText(nama);

        Chip chipStatus = findViewById(R.id.chipStatus);
        chipStatus.setText(STATUS_ADMIN.equals(status)
                ? R.string.chip_status_admin
                : R.string.chip_status_user);
    }

    private void konfirmasiLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_judul_logout)
                .setMessage(R.string.dialog_pesan_logout)
                .setIcon(R.drawable.ic_logout)
                .setNegativeButton(R.string.aksi_batal, null)
                .setPositiveButton(R.string.aksi_keluar, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
