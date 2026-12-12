package com.example.angsurinaja;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.AkunPengguna;
import com.example.angsurinaja.model.Kredit;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.util.HakAkses;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "extra_username";
    public static final String EXTRA_PERAN = "extra_peran";

    private BottomNavigationView bottomNav;
    private Peran peran;
    private String username;
    private int tabAwalKredit = 0;

    public static int labelStatus(Peran peran) {
        if (peran == Peran.ADMIN) return R.string.chip_status_admin;
        if (peran == Peran.KARYAWAN) return R.string.chip_status_karyawan;
        return R.string.chip_status_pelanggan;
    }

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

        username = getIntent().getStringExtra(EXTRA_USERNAME);
        AkunPengguna akun = DataStore.getInstance().cariAkun(username);
        if (akun == null) {
            keLogin();
            return;
        }
        username = akun.getUsername();
        peran = Peran.dariNama(getIntent().getStringExtra(EXTRA_PERAN));
        if (peran != akun.getPeran()) {
            peran = akun.getPeran();
        }
        perbaruiHeader();

        findViewById(R.id.btnLogout).setOnClickListener(v -> konfirmasiLogout());
        findViewById(R.id.cardAvatar).setOnClickListener(v -> bukaProfil());
        findViewById(R.id.layoutNamaPengguna).setOnClickListener(v -> bukaProfil());

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_beranda) {
                fragment = HomeFragment.newInstance(peran, username);
            } else if (id == R.id.nav_kredit) {
                fragment = KreditFragment.newInstance(peran, username, tabAwalKredit);
            } else if (id == R.id.nav_manajemen) {
                fragment = ManajemenFragment.newInstance(peran, username);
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
        bottomNav.setOnItemReselectedListener(item -> getSupportFragmentManager()
                .popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE));

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_beranda);
            tampilkanPengingatCicilan(akun);
        }
    }

    public void bukaMenu(int idMenu) {
        bukaMenu(idMenu, 0);
    }

    public void bukaMenu(int idMenu, int indeksTab) {
        tabAwalKredit = indeksTab;
        bottomNav.setSelectedItemId(idMenu);
    }

    public void bukaProfil() {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.findFragmentById(R.id.fragmentContainer) instanceof ProfilFragment) return;
        manager.beginTransaction()
                .replace(R.id.fragmentContainer, ProfilFragment.newInstance(peran, username))
                .addToBackStack(null)
                .commit();
    }

    public void perbaruiHeader() {
        AkunPengguna akun = DataStore.getInstance().cariAkun(username);
        if (akun == null) return;
        String nama = akun.getNamaLengkap() == null ? "" : akun.getNamaLengkap().trim();
        if (nama.isEmpty()) {
            nama = akun.getUsername();
        }
        if (nama.isEmpty()) {
            nama = getString(R.string.nama_pengguna_bawaan);
        } else {
            nama = nama.substring(0, 1).toUpperCase(Locale.ROOT) + nama.substring(1);
        }
        ((TextView) findViewById(R.id.tvNamaPengguna)).setText(nama);
        ((Chip) findViewById(R.id.chipStatus)).setText(labelStatus(peran));

        ImageView ivAvatarFoto = findViewById(R.id.ivAvatarFoto);
        boolean adaFoto = akun.getFoto() != null;
        ivAvatarFoto.setVisibility(adaFoto ? View.VISIBLE : View.GONE);
        findViewById(R.id.ivAvatarIkon).setVisibility(adaFoto ? View.GONE : View.VISIBLE);
        if (adaFoto) {
            Glide.with(this).load(akun.getFoto()).centerCrop().into(ivAvatarFoto);
        }
    }

    private void tampilkanPengingatCicilan(AkunPengguna akun) {
        if (!HakAkses.boleh(peran, HakAkses.Izin.LIHAT_PENGINGAT_CICILAN)) return;
        long sekarang = System.currentTimeMillis();
        Kredit kredit = DataStore.getInstance().kreditJatuhTempoTerdekat(akun.getIdTerkait());
        if (!TampilanKredit.perluDiingatkan(kredit, sekarang)) return;
        boolean terlambat = TampilanKredit.sisaHari(kredit, sekarang) < 0;
        new MaterialAlertDialogBuilder(this)
                .setTitle(terlambat ? R.string.judul_pengingat_terlambat : R.string.judul_pengingat_segera)
                .setMessage(TampilanKredit.teksPengingat(this, kredit, sekarang))
                .setIcon(R.drawable.ic_jadwal)
                .setNegativeButton(R.string.aksi_nanti, null)
                .setPositiveButton(R.string.aksi_lihat_kredit_saya, (d, w) -> bukaMenu(R.id.nav_kredit, 1))
                .show();
    }

    private void konfirmasiLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_judul_logout)
                .setMessage(R.string.dialog_pesan_logout)
                .setIcon(R.drawable.ic_logout)
                .setNegativeButton(R.string.aksi_batal, null)
                .setPositiveButton(R.string.aksi_keluar, (dialog, which) -> keLogin())
                .show();
    }

    private void keLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
