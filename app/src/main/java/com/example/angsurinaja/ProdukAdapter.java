package com.example.angsurinaja;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.example.angsurinaja.model.Produk;
import com.google.android.material.button.MaterialButton;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProdukAdapter extends RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder> {
    private final List<Produk> daftarProduk;
    private final NumberFormat formatRupiah;

    public ProdukAdapter(List<Produk> daftarProduk) {
        this.daftarProduk = daftarProduk;
        Locale localeIndonesia = new Locale("in", "ID");
        formatRupiah = NumberFormat.getCurrencyInstance(localeIndonesia);
        formatRupiah.setMaximumFractionDigits(0);
        formatRupiah.setMinimumFractionDigits(0);
    }

    @NonNull
    @Override
    public ProdukViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produk, parent, false);
        return new ProdukViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdukViewHolder holder, int position) {
        Produk produk = daftarProduk.get(position);
        holder.tvNamaProduk.setText(produk.getNama());
        BigDecimal harga = produk.getHarga() == null ? BigDecimal.ZERO : produk.getHarga();
        holder.tvHargaProduk.setText(formatRupiah.format(harga));

        Glide.with(holder.itemView.getContext())
                .load(produk.getImageUrl())
                .placeholder(R.drawable.ic_elektronik)
                .error(R.drawable.ic_elektronik)
                .transform(new CenterCrop())
                .into(holder.ivProduk);

        View.OnClickListener bukaSimulasi = v -> bukaSimulasi(v.getContext(), produk);
        holder.itemView.setOnClickListener(bukaSimulasi);
        holder.btnBeli.setOnClickListener(bukaSimulasi);
    }

    private void bukaSimulasi(Context context, Produk produk) {
        Bundle arguments = new Bundle();
        arguments.putString(SimulasiKreditFragment.ARG_PRODUK_NAMA, produk.getNama());
        arguments.putString(
                SimulasiKreditFragment.ARG_PRODUK_HARGA,
                produk.getHarga() == null ? BigDecimal.ZERO.toPlainString() : produk.getHarga().toPlainString());
        arguments.putString(SimulasiKreditFragment.ARG_PRODUK_ID, produk.getId());

        FragmentActivity activity = findFragmentActivity(context);
        SimulasiKreditFragment fragment = new SimulasiKreditFragment();
        fragment.setArguments(arguments);
        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    private FragmentActivity findFragmentActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof FragmentActivity) {
                return (FragmentActivity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        throw new IllegalStateException("ProdukAdapter harus digunakan di dalam FragmentActivity.");
    }

    @Override
    public int getItemCount() {
        return daftarProduk.size();
    }

    static class ProdukViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduk;
        final TextView tvNamaProduk;
        final TextView tvHargaProduk;
        final MaterialButton btnBeli;

        ProdukViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduk = itemView.findViewById(R.id.ivProduk);
            tvNamaProduk = itemView.findViewById(R.id.tvNamaProduk);
            tvHargaProduk = itemView.findViewById(R.id.tvHargaProduk);
            btnBeli = itemView.findViewById(R.id.btnBeli);
        }
    }
}
