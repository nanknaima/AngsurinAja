package com.example.angsurinaja;

import android.app.Application;

import com.example.angsurinaja.data.DataStore;

public class AngsurinAjaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DataStore.getInstance().isiDataContohJikaKosong();
    }
}
