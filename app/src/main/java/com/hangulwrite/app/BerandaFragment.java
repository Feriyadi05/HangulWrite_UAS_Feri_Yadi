package com.hangulwrite.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class BerandaFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_beranda, container, false);

        DataRepository repo = new DataRepository(requireContext());
        ProgresManager progres = new ProgresManager(requireContext());
        List<Pelajaran> daftar = repo.getDaftarPelajaran();

        isiKartuLanjut(view, daftar, progres);
        isiProgresKelompok(view, daftar, progres);
        pasangKlik(view);

        return view;
    }

    // Kartu hijau: tampilkan pelajaran pertama yang belum selesai
    private void isiKartuLanjut(View view, List<Pelajaran> daftar, ProgresManager progres) {
        if (daftar.isEmpty()) return;

        Pelajaran target = daftar.get(daftar.size() - 1);
        for (Pelajaran p : daftar) {
            if (!progres.isSelesai(p.getIdPelajaran())) {
                target = p;
                break;
            }
        }

        TextView judul = view.findViewById(R.id.txt_judul_lanjut);
        TextView sub = view.findViewById(R.id.txt_sub_lanjut);
        judul.setText(target.getJudul());
        sub.setText("Pelajaran " + target.getUrutan() + " · " + namaKelompok(target.getKelompok()));
    }

    // Dua kartu bawah: hitung pelajaran selesai per kategori
    private void isiProgresKelompok(View view, List<Pelajaran> daftar, ProgresManager progres) {
        int totalHuruf = 0, selesaiHuruf = 0, totalAngka = 0, selesaiAngka = 0;

        for (Pelajaran p : daftar) {
            boolean selesai = progres.isSelesai(p.getIdPelajaran());
            if (p.getKelompok().startsWith("angka")) {
                totalAngka++;
                if (selesai) selesaiAngka++;
            } else {
                totalHuruf++;
                if (selesai) selesaiHuruf++;
            }
        }

        atur(view, R.id.progress_huruf, R.id.txt_progres_huruf, selesaiHuruf, totalHuruf);
        atur(view, R.id.progress_angka, R.id.txt_progres_angka, selesaiAngka, totalAngka);
    }

    private void atur(View view, int idBar, int idTeks, int selesai, int total) {
        ProgressBar bar = view.findViewById(idBar);
        TextView teks = view.findViewById(idTeks);
        bar.setProgress(total == 0 ? 0 : selesai * 100 / total);
        teks.setText(selesai + " / " + total + " pelajaran");
    }

    private void pasangKlik(View view) {
        view.findViewById(R.id.card_huruf).setOnClickListener(v -> pindahTab(R.id.nav_materi));
        view.findViewById(R.id.card_angka).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new AngkaFragment())
                        .addToBackStack(null)
                        .commit());
        view.findViewById(R.id.btn_lanjut).setOnClickListener(v -> pindahTab(R.id.nav_latihan));
    }

    private void pindahTab(int idMenu) {
        BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(idMenu);
    }

    private String namaKelompok(String kelompok) {
        switch (kelompok) {
            case "vokal": return "Vokal dasar";
            case "konsonan": return "Konsonan dasar";
            case "angka_sino": return "Angka Sino-Korea";
            case "angka_asli": return "Angka asli Korea";
            default: return kelompok;
        }
    }
}