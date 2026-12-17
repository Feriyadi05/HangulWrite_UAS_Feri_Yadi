package com.hangulwrite.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DataRepository {

    private final Context context;

    public DataRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    // Membaca isi satu file di folder assets menjadi teks
    private String bacaFile(String namaFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = context.getAssets().open(namaFile);
             BufferedReader br = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                sb.append(baris).append('\n');
            }
        }
        return sb.toString();
    }

    public List<Pelajaran> getDaftarPelajaran() {
        List<Pelajaran> hasil = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(bacaFile("pelajaran.json"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                hasil.add(new Pelajaran(
                        o.getInt("id_pelajaran"),
                        o.getString("kelompok"),
                        o.getString("judul"),
                        o.getInt("urutan"),
                        o.getInt("jumlah_tahap")));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    private List<Materi> bacaMateri(String namaFile) {
        List<Materi> hasil = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(bacaFile(namaFile));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                hasil.add(new Materi(
                        o.getInt("id_materi"),
                        o.getInt("id_pelajaran"),
                        o.getString("kategori"),
                        o.getString("judul"),
                        o.getString("karakter"),
                        o.getString("pelafalan"),
                        o.getString("arti"),
                        o.getString("urutan_goresan")));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    public List<Materi> getMateriHuruf() {
        return bacaMateri("huruf_hangul.json");
    }

    public List<Materi> getMateriAngka() {
        return bacaMateri("angka_korea.json");
    }

    // Semua karakter milik satu pelajaran (huruf dan angka digabung)
    public List<Materi> getMateriByPelajaran(int idPelajaran) {
        List<Materi> semua = new ArrayList<>(getMateriHuruf());
        semua.addAll(getMateriAngka());
        List<Materi> hasil = new ArrayList<>();
        for (Materi m : semua) {
            if (m.getIdPelajaran() == idPelajaran) {
                hasil.add(m);
            }
        }
        return hasil;
    }
}