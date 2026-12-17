package com.hangulwrite.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class MateriFragment extends Fragment {

    private DataRepository repo;
    private ProgresManager progres;
    private List<Pelajaran> semuaPelajaran;

    private RecyclerView rv;
    private TextView txtKosong, txtJudulKelompok, txtInfoKelompok;
    private TextView tabVokal, tabKonsonan, tabGabungan;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materi, container, false);

        repo = new DataRepository(requireContext());
        progres = new ProgresManager(requireContext());
        semuaPelajaran = repo.getDaftarPelajaran();

        rv = view.findViewById(R.id.rv_pelajaran);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        txtKosong = view.findViewById(R.id.txt_kosong);
        txtJudulKelompok = view.findViewById(R.id.txt_judul_kelompok);
        txtInfoKelompok = view.findViewById(R.id.txt_info_kelompok);
        tabVokal = view.findViewById(R.id.tab_vokal);
        tabKonsonan = view.findViewById(R.id.tab_konsonan);
        tabGabungan = view.findViewById(R.id.tab_gabungan);

        isiKartuProgres(view);

        tabVokal.setOnClickListener(v -> tampilkanTab(0));
        tabKonsonan.setOnClickListener(v -> tampilkanTab(1));
        tabGabungan.setOnClickListener(v -> tampilkanTab(2));
        tampilkanTab(0);

        return view;
    }

    // Kartu hijau tua: progres huruf (vokal + konsonan)
    private void isiKartuProgres(View view) {
        int total = 0, selesai = 0;
        for (Pelajaran p : semuaPelajaran) {
            if (!p.getKelompok().startsWith("angka")) {
                total++;
                if (progres.isSelesai(p.getIdPelajaran())) selesai++;
            }
        }
        int persen = total == 0 ? 0 : selesai * 100 / total;

        ((TextView) view.findViewById(R.id.txt_persen)).setText(persen + "%");
        ((ProgressBar) view.findViewById(R.id.progress_materi)).setProgress(persen);
        ((TextView) view.findViewById(R.id.txt_ringkas))
                .setText(selesai + " dari " + total + " pelajaran selesai");
    }

    // Pelajaran pertama (urut) yang belum selesai = pelajaran aktif
    private int cariIdAktif() {
        for (Pelajaran p : semuaPelajaran) {
            if (!progres.isSelesai(p.getIdPelajaran())) {
                return p.getIdPelajaran();
            }
        }
        return -1;
    }

    private void tampilkanTab(int indeks) {
        aturTampilanTab(indeks);

        String kelompok;
        String judul;
        if (indeks == 0) {
            kelompok = "vokal";
            judul = "Vokal dasar";
        } else if (indeks == 1) {
            kelompok = "konsonan";
            judul = "Konsonan dasar";
        } else {
            txtJudulKelompok.setText("Huruf gabungan");
            txtInfoKelompok.setText("");
            rv.setVisibility(View.GONE);
            txtKosong.setVisibility(View.VISIBLE);
            return;
        }

        List<Pelajaran> terpilih = new ArrayList<>();
        int jumlahHuruf = 0;
        for (Pelajaran p : semuaPelajaran) {
            if (p.getKelompok().equals(kelompok)) {
                terpilih.add(p);
                jumlahHuruf += repo.getMateriByPelajaran(p.getIdPelajaran()).size();
            }
        }

        txtJudulKelompok.setText(judul);
        txtInfoKelompok.setText(jumlahHuruf + " huruf · " + terpilih.size() + " pelajaran");
        txtKosong.setVisibility(View.GONE);
        rv.setVisibility(View.VISIBLE);

        rv.setAdapter(new PelajaranAdapter(terpilih, progres, cariIdAktif(),
                (pelajaran, terkunci) -> {
                    if (terkunci) {
                        Toast.makeText(requireContext(),
                                "Selesaikan pelajaran sebelumnya dulu",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        BottomNavigationView nav =
                                requireActivity().findViewById(R.id.bottom_nav);
                        nav.setSelectedItemId(R.id.nav_latihan);
                    }
                }));
    }

    private void aturTampilanTab(int indeks) {
        TextView[] semua = {tabVokal, tabKonsonan, tabGabungan};
        int putih = ContextCompat.getColor(requireContext(), R.color.white);
        int abu = ContextCompat.getColor(requireContext(), R.color.hangul_muted);
        for (int i = 0; i < semua.length; i++) {
            if (i == indeks) {
                semua[i].setBackgroundResource(R.drawable.bg_tab_selected);
                semua[i].setTextColor(putih);
            } else {
                semua[i].setBackground(null);
                semua[i].setTextColor(abu);
            }
        }
    }
}