package com.hangulwrite.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProgresManager {

    private static final String NAMA_PREF = "progres_hangulwrite";
    private static final String KUNCI_SELESAI = "pelajaran_selesai";
    private static final String KUNCI_MODE = "mode_latihan";

    private final SharedPreferences pref;
    private final Context appContext;

    public ProgresManager(Context context) {
        appContext = context.getApplicationContext();
        pref = appContext.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE);
    }

    public boolean isSelesai(int idPelajaran) {
        Set<String> selesai = pref.getStringSet(KUNCI_SELESAI, new HashSet<>());
        return selesai.contains(String.valueOf(idPelajaran));
    }

    public void sinkronkanCloud() {
        Set<String> selesai = new HashSet<>(pref.getStringSet(KUNCI_SELESAI, new HashSet<>()));
        FirebaseProgressSync.sync(appContext, selesai);
    }

    public void tandaiSelesai(int idPelajaran) {
        Set<String> selesai = new HashSet<>(pref.getStringSet(KUNCI_SELESAI, new HashSet<>()));
        selesai.add(String.valueOf(idPelajaran));
        pref.edit().putStringSet(KUNCI_SELESAI, selesai).apply();
        FirebaseProgressSync.sync(appContext, selesai);
    }

    public int hitungSelesai(List<Pelajaran> daftar) {
        int jumlah = 0;
        for (Pelajaran p : daftar) {
            if (isSelesai(p.getIdPelajaran())) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // Menghapus semua progres (dipakai tombol "Atur ulang progres")
    public void reset() {
        pref.edit().remove(KUNCI_SELESAI).apply();
        FirebaseProgressSync.reset();
    }

    // Menyimpan pilihan jenis latihan (misalnya "angka") untuk dibaca layar Latihan
    public void setModeLatihan(String mode) {
        pref.edit().putString(KUNCI_MODE, mode).apply();
    }

    // Mengambil pilihan itu sekali pakai, lalu menghapusnya
    public String ambilModeLatihan() {
        String mode = pref.getString(KUNCI_MODE, "");
        pref.edit().remove(KUNCI_MODE).apply();
        return mode;
    }
}