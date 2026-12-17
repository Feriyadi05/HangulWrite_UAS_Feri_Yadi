package com.hangulwrite.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class AngkaFragment extends Fragment {

    private DataRepository repo;
    private RecyclerView rv;
    private TextView tabSino, tabAsli, txtInfoIsi, txtJudulSet, txtDetail;
    private KoreanVoice suara;
    private Materi materiTerpilih;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_angka, container, false);

        repo = new DataRepository(requireContext());
        suara = new KoreanVoice(requireContext());

        rv = view.findViewById(R.id.rv_angka);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 5));
        tabSino = view.findViewById(R.id.tab_sino);
        tabAsli = view.findViewById(R.id.tab_asli);
        txtInfoIsi = view.findViewById(R.id.txt_info_isi);
        txtJudulSet = view.findViewById(R.id.txt_judul_set);
        txtDetail = view.findViewById(R.id.txt_detail);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        tabSino.setOnClickListener(v -> tampilkan(true));
        tabAsli.setOnClickListener(v -> tampilkan(false));

        view.findViewById(R.id.btn_suara_angka).setOnClickListener(v -> {
            if (materiTerpilih != null) suara.ucapkan(materiTerpilih.getPelafalan());
        });

        view.findViewById(R.id.btn_latihan_angka).setOnClickListener(v -> {
            new ProgresManager(requireContext()).setModeLatihan("angka");
            BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
            nav.setSelectedItemId(R.id.nav_latihan);
        });

        tampilkan(true);
        return view;
    }

    private void tampilkan(boolean sino) {
        aturTab(sino);

        String kelompok = sino ? "angka_sino" : "angka_asli";
        int idPelajaran = -1;
        for (Pelajaran p : repo.getDaftarPelajaran()) {
            if (p.getKelompok().equals(kelompok)) {
                idPelajaran = p.getIdPelajaran();
                break;
            }
        }

        List<Materi> daftar = new ArrayList<>();
        for (Materi m : repo.getMateriAngka()) {
            if (m.getIdPelajaran() == idPelajaran) {
                daftar.add(m);
            }
        }

        txtJudulSet.setText(sino ? "Angka Sino-Korea" : "Angka asli Korea");
        txtInfoIsi.setText(sino
                ? "Untuk tanggal, uang, dan nomor telepon."
                : "Untuk menghitung benda, usia, dan jam.");
        txtDetail.setText("Ketuk angka untuk melihat bacaannya.");

        materiTerpilih = daftar.isEmpty() ? null : daftar.get(0);
        rv.setAdapter(new AngkaAdapter(daftar, m -> {
            materiTerpilih = m;
            txtDetail.setText("Angka " + m.getArti() + "  ·  " + m.getKarakter()
                    + "  dibaca  " + m.getPelafalan());
        }));
    }

    private void aturTab(boolean sino) {
        int putih = ContextCompat.getColor(requireContext(), R.color.white);
        int abu = ContextCompat.getColor(requireContext(), R.color.hangul_muted);
        if (sino) {
            tabSino.setBackgroundResource(R.drawable.bg_tab_selected);
            tabSino.setTextColor(putih);
            tabAsli.setBackground(null);
            tabAsli.setTextColor(abu);
        } else {
            tabAsli.setBackgroundResource(R.drawable.bg_tab_selected);
            tabAsli.setTextColor(putih);
            tabSino.setBackground(null);
            tabSino.setTextColor(abu);
        }
    }
}