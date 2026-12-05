package com.example.angsurinaja;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DaftarKreditActivity extends AppCompatActivity {

    // Kunci untuk data yang dikirim lewat Intent
    public static final String EXTRA_JENIS = "EXTRA_JENIS";
    public static final String SEMUA = "SEMUA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_daftar_kredit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Menerima data yang dikirim dari Home
        String jenis = getIntent().getStringExtra(EXTRA_JENIS);
        TextView tvJudulDaftar = findViewById(R.id.tvJudulDaftar);
        tvJudulDaftar.setText("Daftar kredit: " + jenis);
    }
}