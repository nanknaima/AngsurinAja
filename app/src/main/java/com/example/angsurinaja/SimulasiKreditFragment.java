package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class SimulasiKreditFragment extends Fragment {
    public static final String ARG_PRODUK_NAMA = "produk_nama";
    public static final String ARG_PRODUK_HARGA = "produk_harga";
    public static final String ARG_PRODUK_ID = "produk_id";

    public SimulasiKreditFragment() {
        super(R.layout.fragment_simulasi_kredit);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        if (arguments == null) {
            return;
        }

        String namaProduk = arguments.getString(ARG_PRODUK_NAMA);
        String hargaProduk = arguments.getString(ARG_PRODUK_HARGA);
        TextView tvProdukTerpilih = view.findViewById(R.id.tvProdukTerpilih);
        if (namaProduk != null && hargaProduk != null) {
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
            formatRupiah.setMaximumFractionDigits(0);
            formatRupiah.setMinimumFractionDigits(0);
            tvProdukTerpilih.setText(
                    namaProduk + " - " + formatRupiah.format(new BigDecimal(hargaProduk)));
        }
    }
}
