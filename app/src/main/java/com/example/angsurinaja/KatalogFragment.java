package com.example.angsurinaja;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.JenisKredit;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.model.Produk;
import com.example.angsurinaja.util.FotoUtil;
import com.example.angsurinaja.util.HakAkses;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class KatalogFragment extends Fragment {
    private final List<Produk> listProdukFiltered = new ArrayList<>();
    private ProdukAdapter adapter;
    private TextInputEditText etSearch;
    private ChipGroup categoryChips;
    private TextView tvKatalogKosong;
    private Peran peran = Peran.PELANGGAN;
    private Consumer<String> penerimaFoto;

    private final ActivityResultLauncher<String> pemilihGambar = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                Consumer<String> penerima = penerimaFoto;
                penerimaFoto = null;
                if (penerima == null || uri == null) return;
                penerima.accept(FotoUtil.salinKeInternal(requireContext(), uri, "barang"));
            });

    private final KelolaBarang.PemilihFoto pemilihFoto = hasil -> {
        penerimaFoto = hasil;
        pemilihGambar.launch("image/*");
    };

    public KatalogFragment() {
        super(R.layout.fragment_katalog);
    }

    public static KatalogFragment newInstance(Peran peran, String username) {
        KatalogFragment fragment = new KatalogFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        peran = ArgumenPengguna.peran(getArguments());

        RecyclerView rvProduk = view.findViewById(R.id.rvProduk);
        rvProduk.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new ProdukAdapter(listProdukFiltered,
                produk -> KelolaBarang.tampilkanDetail(this, produk, peran, pemilihFoto, this::muatData));
        rvProduk.setAdapter(adapter);

        etSearch = view.findViewById(R.id.etSearch);
        categoryChips = view.findViewById(R.id.categoryChips);
        tvKatalogKosong = view.findViewById(R.id.tvKatalogKosong);

        boolean bolehKelola = HakAkses.boleh(peran, HakAkses.Izin.KELOLA_BARANG);
        view.findViewById(R.id.layoutAksiKatalog).setVisibility(bolehKelola ? View.VISIBLE : View.GONE);
        if (bolehKelola) {
            view.findViewById(R.id.btnTambahBarangKatalog).setOnClickListener(v ->
                    KelolaBarang.tampilkanFormBarang(this, null, pemilihFoto, this::muatData));
            view.findViewById(R.id.btnBarangMasukKatalog).setOnClickListener(v ->
                    KelolaBarang.tampilkanFormBarangMasuk(this, null, this::muatData));
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                muatData();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        categoryChips.setOnCheckedStateChangeListener((group, checkedIds) -> muatData());
        muatData();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) muatData();
    }

    private void muatData() {
        if (adapter == null || etSearch == null) return;
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString();
        String queryNormal = query.trim().toLowerCase(Locale.ROOT);
        JenisKredit kategori = kategoriTerpilih(categoryChips);

        listProdukFiltered.clear();
        for (Produk produk : DataStore.getInstance().semuaProduk()) {
            String nama = produk.getNama() == null ? "" : produk.getNama().toLowerCase(Locale.ROOT);
            boolean cocokNama = nama.contains(queryNormal);
            boolean cocokKategori = kategori == null || produk.getKategori() == kategori;
            if (cocokNama && cocokKategori) {
                listProdukFiltered.add(produk);
            }
        }
        adapter.notifyDataSetChanged();
        tvKatalogKosong.setVisibility(listProdukFiltered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Nullable
    private JenisKredit kategoriTerpilih(ChipGroup group) {
        int checkedId = group.getCheckedChipId();
        if (checkedId == R.id.chipElektronik) return JenisKredit.ELEKTRONIK;
        if (checkedId == R.id.chipKendaraan) return JenisKredit.KENDARAAN;
        if (checkedId == R.id.chipRumahTangga) return JenisKredit.SEMBAKO;
        return null;
    }
}
