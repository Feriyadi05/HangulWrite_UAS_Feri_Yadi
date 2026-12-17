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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class ProgresFragment extends Fragment {

    private ProgresManager progres;
    private List<Pelajaran> daftar;
    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_progres, container, false);

        progres = new ProgresManager(requireContext());
        daftar = new DataRepository(requireContext()).getDaftarPelajaran();

        RecyclerView rv = root.findViewById(R.id.rv_semua);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        root.findViewById(R.id.btn_reset).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Atur ulang progres?")
                        .setMessage("Semua pelajaran akan kembali terkunci kecuali yang pertama.")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Atur ulang", (dialog, which) -> {
                            progres.reset();
                            tampilkan();
                            Toast.makeText(requireContext(), "Progres diatur ulang",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .show());

        tampilkan();
        return root;
    }

    // Mengisi ringkasan dan daftar dari data terbaru
    private void tampilkan() {
        int total = daftar.size();
        int selesai = progres.hitungSelesai(daftar);
        int persen = total == 0 ? 0 : selesai * 100 / total;

        ((TextView) root.findViewById(R.id.txt_persen_total)).setText(persen + "%");
        ((ProgressBar) root.findViewById(R.id.progress_total)).setProgress(persen);
        ((TextView) root.findViewById(R.id.txt_ringkas_total))
                .setText(selesai + " dari " + total + " pelajaran selesai");
        ((TextView) root.findViewById(R.id.txt_jumlah_selesai)).setText(String.valueOf(selesai));
        ((TextView) root.findViewById(R.id.txt_jumlah_sisa)).setText(String.valueOf(total - selesai));

        RecyclerView rv = root.findViewById(R.id.rv_semua);
        rv.setAdapter(new PelajaranAdapter(daftar, progres, cariIdAktif(),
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

    // Pelajaran pertama yang belum selesai = pelajaran aktif
    private int cariIdAktif() {
        for (Pelajaran p : daftar) {
            if (!progres.isSelesai(p.getIdPelajaran())) {
                return p.getIdPelajaran();
            }
        }
        return -1;
    }
}