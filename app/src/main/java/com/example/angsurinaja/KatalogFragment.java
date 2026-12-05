package com.example.angsurinaja;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.angsurinaja.model.Produk;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KatalogFragment extends Fragment {
    private final List<Produk> listProdukFull = new ArrayList<>();
    private final List<Produk> listProdukFiltered = new ArrayList<>();
    private ProdukAdapter adapter;

    public KatalogFragment() {
        super(R.layout.fragment_katalog);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvProduk = view.findViewById(R.id.rvProduk);
        rvProduk.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvProduk.setHasFixedSize(true);

        listProdukFull.clear();
        listProdukFull.add(new Produk(
                "produk-elektronik-001",
                "Smartphone Android",
                "Smartphone layar lebar dengan garansi resmi.",
                Produk.Kategori.ELEKTRONIK,
                new BigDecimal("3499000"),
                12,
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80"
        ));
        listProdukFull.add(new Produk(
                "produk-kendaraan-001",
                "Sepeda Motor",
                "Sepeda motor irit untuk kebutuhan harian.",
                Produk.Kategori.KENDARAAN,
                new BigDecimal("18500000"),
                5,
                "https://images.unsplash.com/photo-1558981806-ec527fa84c39?auto=format&fit=crop&w=800&q=80"
        ));
        listProdukFull.add(new Produk(
                "produk-rumah-tangga-001",
                "Mesin Cuci",
                "Mesin cuci hemat energi untuk kebutuhan keluarga.",
                Produk.Kategori.ALAT_RUMAH_TANGGA,
                new BigDecimal("2799000"),
                8,
                "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?auto=format&fit=crop&w=800&q=80"
        ));

        listProdukFiltered.clear();
        listProdukFiltered.addAll(listProdukFull);
        adapter = new ProdukAdapter(listProdukFiltered);
        rvProduk.setAdapter(adapter);

        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        ChipGroup categoryChips = view.findViewById(R.id.categoryChips);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterData(s.toString(), kategoriTerpilih(categoryChips));
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        categoryChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            String query = etSearch.getText() == null ? "" : etSearch.getText().toString();
            filterData(query, kategoriTerpilih(group));
        });
    }

    private void filterData(String query, Produk.Kategori kategori) {
        if (adapter == null) return;

        listProdukFiltered.clear();
        String queryNormal = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        for (Produk produk : listProdukFull) {
            String nama = produk.getNama() == null
                    ? ""
                    : produk.getNama().toLowerCase(Locale.ROOT);
            boolean cocokNama = nama.contains(queryNormal);
            boolean cocokKategori = kategori == null || produk.getKategori() == kategori;

            if (cocokNama && cocokKategori) {
                listProdukFiltered.add(produk);
            }
        }

        adapter.notifyDataSetChanged();
    }

    @Nullable
    private Produk.Kategori kategoriTerpilih(ChipGroup group) {
        int checkedId = group.getCheckedChipId();
        if (checkedId == R.id.chipElektronik) return Produk.Kategori.ELEKTRONIK;
        if (checkedId == R.id.chipKendaraan) return Produk.Kategori.KENDARAAN;
        if (checkedId == R.id.chipRumahTangga) return Produk.Kategori.ALAT_RUMAH_TANGGA;
        return null;
    }
}
