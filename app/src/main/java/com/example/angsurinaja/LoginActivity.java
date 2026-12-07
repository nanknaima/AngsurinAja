package com.example.angsurinaja;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private Spinner spinnerStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spinnerStatus = findViewById(R.id.spinnerStatus);

        ArrayAdapter<CharSequence> adapterStatus = ArrayAdapter.createFromResource(
                this, R.array.daftar_status, android.R.layout.simple_spinner_item);
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapterStatus);

        findViewById(R.id.btnLogin).setOnClickListener(v -> prosesLogin());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetForm());
        findViewById(R.id.tvKeRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void prosesLogin() {
        String username = teksDari(etUsername);
        String password = teksDari(etPassword);
        String status = spinnerStatus.getSelectedItem().toString();

        tilUsername.setError(username.isEmpty() ? getString(R.string.error_username_kosong) : null);
        tilPassword.setError(password.isEmpty() ? getString(R.string.error_password_kosong) : null);
        if (username.isEmpty() || password.isEmpty()) {
            return;
        }

        if (!akunValid(username, password, status)) {
            Toast.makeText(this, R.string.pesan_login_gagal, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, getString(R.string.format_login_berhasil, status), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra(DashboardActivity.EXTRA_USERNAME, username.toLowerCase(Locale.ROOT));
        intent.putExtra(DashboardActivity.EXTRA_STATUS, status);
        startActivity(intent);
        finish();
    }

    private boolean akunValid(String username, String password, String status) {
        if (DashboardActivity.STATUS_ADMIN.equals(status)) {
            return username.equalsIgnoreCase("nanang") && password.equals("admin123");
        }
        if (DashboardActivity.STATUS_USER.equals(status)) {
            return username.equalsIgnoreCase("kasir") && password.equals("kasir123");
        }
        return false;
    }

    private void resetForm() {
        etUsername.setText("");
        etPassword.setText("");
        tilUsername.setError(null);
        tilPassword.setError(null);
        spinnerStatus.setSelection(0);
        etUsername.requestFocus();
    }

    private String teksDari(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
