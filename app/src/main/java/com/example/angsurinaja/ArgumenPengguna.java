package com.example.angsurinaja;

import android.os.Bundle;

import com.example.angsurinaja.model.Peran;

public class ArgumenPengguna {
    public static final String ARG_PERAN = "peran";
    public static final String ARG_USERNAME = "username";

    private ArgumenPengguna() { }

    public static Bundle buat(Peran peran, String username) {
        Bundle arguments = new Bundle();
        arguments.putString(ARG_PERAN, peran.name());
        arguments.putString(ARG_USERNAME, username);
        return arguments;
    }

    public static Peran peran(Bundle arguments) {
        return Peran.dariNama(arguments == null ? null : arguments.getString(ARG_PERAN));
    }

    public static String username(Bundle arguments) {
        return arguments == null ? null : arguments.getString(ARG_USERNAME);
    }
}
