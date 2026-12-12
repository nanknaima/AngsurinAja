package com.example.angsurinaja;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.angsurinaja.model.PilihanTenor;
import com.example.angsurinaja.model.Produk;
import com.example.angsurinaja.util.FormatUtil;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProdukAdapter extends RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder> {

    public interface PendengarProduk {
        void produkDipilih(Produk produk);
    }

    private final List<Produk> daftarProduk;
    private final PendengarProduk pendengar;

    public ProdukAdapter(List<Produk> daftarProduk, PendengarProduk pendengar) {
        this.daftarProduk = daftarProduk;
        this.pendengar = pendengar;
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
        Context context = holder.itemView.getContext();
        holder.tvNamaProduk.setText(produk.getNama());
        holder.tvHargaProduk.setText(context.getString(R.string.format_harga_cash,
                FormatUtil.rupiah(produk.getHarga())));

        PilihanTenor tenor = produk.tenorAngsuranTerendah();
        if (tenor == null) {
            holder.tvHargaKredit.setText(R.string.label_belum_ada_tenor);
            holder.tvAngsuranProduk.setText("");
        } else {
            holder.tvHargaKredit.setText(context.getString(R.string.format_harga_kredit,
                    FormatUtil.rupiah(tenor.getTotalHargaKredit())));
            holder.tvAngsuranProduk.setText(context.getString(R.string.format_angsuran_tenor,
                    FormatUtil.rupiah(tenor.getAngsuranPerBulan()), tenor.getTenorBulan()));
        }
        KelolaBarang.aturLabelStok(holder.tvStokProduk, produk);
        KelolaBarang.tampilkanFoto(holder.ivProduk, produk);

        View.OnClickListener bukaDetail = v -> pendengar.produkDipilih(produk);
        holder.itemView.setOnClickListener(bukaDetail);
        holder.btnBeli.setOnClickListener(bukaDetail);
    }

    @Override
    public int getItemCount() {
        return daftarProduk.size();
    }

    static class ProdukViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduk;
        final TextView tvNamaProduk;
        final TextView tvHargaProduk;
        final TextView tvHargaKredit;
        final TextView tvAngsuranProduk;
        final TextView tvStokProduk;
        final MaterialButton btnBeli;

        ProdukViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduk = itemView.findViewById(R.id.ivProduk);
            tvNamaProduk = itemView.findViewById(R.id.tvNamaProduk);
            tvHargaProduk = itemView.findViewById(R.id.tvHargaProduk);
            tvHargaKredit = itemView.findViewById(R.id.tvHargaKredit);
            tvAngsuranProduk = itemView.findViewById(R.id.tvAngsuranProduk);
            tvStokProduk = itemView.findViewById(R.id.tvStokProduk);
            btnBeli = itemView.findViewById(R.id.btnBeli);
        }
    }
}
