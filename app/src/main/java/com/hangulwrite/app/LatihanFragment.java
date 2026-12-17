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
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.Ink;
import com.google.mlkit.vision.digitalink.RecognitionCandidate;

import java.util.ArrayList;
import java.util.List;

public class LatihanFragment extends Fragment {

    private DrawingView drawingView;
    private TextView txtCounter, txtJudul, txtKarakter, txtPelafalan, txtArti;
    private TextView txtPetunjuk, btnPeriksa, btnPanduan, btnUlangi;
    private TextView txtHasilJudul, txtHasilDetail;
    private ProgressBar progressLatihan;
    private View cardHasil;

    private ProgresManager progres;
    private final List<Materi> daftarKarakter = new ArrayList<>();
    private int idPelajaran = -1;
    private int indeks = 0;
    private boolean sudahBenar = false;

    private DigitalInkRecognizer recognizer;
    private DigitalInkRecognitionModel model;
    private boolean modelSiap = false;
    private KoreanVoice suara;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_latihan, container, false);

        drawingView = view.findViewById(R.id.drawing_view);
        txtCounter = view.findViewById(R.id.txt_counter);
        txtJudul = view.findViewById(R.id.txt_judul_latihan);
        txtKarakter = view.findViewById(R.id.txt_karakter);
        txtPelafalan = view.findViewById(R.id.txt_pelafalan);
        txtArti = view.findViewById(R.id.txt_arti);
        txtPetunjuk = view.findViewById(R.id.txt_petunjuk);
        btnPeriksa = view.findViewById(R.id.btn_periksa);
        btnPanduan = view.findViewById(R.id.btn_panduan);
        btnUlangi = view.findViewById(R.id.btn_ulangi);
        txtHasilJudul = view.findViewById(R.id.txt_hasil_judul);
        txtHasilDetail = view.findViewById(R.id.txt_hasil_detail);
        progressLatihan = view.findViewById(R.id.progress_latihan);
        cardHasil = view.findViewById(R.id.card_hasil);

        progres = new ProgresManager(requireContext());
        suara = new KoreanVoice(requireContext());
        view.findViewById(R.id.btn_suara_latihan).setOnClickListener(v -> {
            if (!daftarKarakter.isEmpty() && indeks < daftarKarakter.size()) {
                suara.ucapkan(daftarKarakter.get(indeks).getPelafalan());
            }
        });

        btnUlangi.setOnClickListener(v -> ulangi());
        btnPanduan.setOnClickListener(v -> togglePanduan());
        btnPeriksa.setOnClickListener(v -> {
            if (sudahBenar) {
                lanjut();
            } else {
                periksa();
            }
        });

        siapkanPelajaran();
        if (daftarKarakter.isEmpty()) {
            tampilkanSemuaSelesai();
        } else {
            tampilkanKarakter();
            siapkanModel();
        }
        return view;
    }

    // ---------- Memilih pelajaran yang akan dilatih ----------

    private void siapkanPelajaran() {
        DataRepository repo = new DataRepository(requireContext());
        boolean modeAngka = "angka".equals(progres.ambilModeLatihan());

        for (Pelajaran p : repo.getDaftarPelajaran()) {
            if (modeAngka && !p.getKelompok().startsWith("angka")) {
                continue;
            }
            if (progres.isSelesai(p.getIdPelajaran())) {
                continue;
            }
            List<Materi> karakter = repo.getMateriByPelajaran(p.getIdPelajaran());
            if (karakter.isEmpty()) {
                // Pelajaran pengantar tanpa karakter: langsung dianggap selesai
                progres.tandaiSelesai(p.getIdPelajaran());
                continue;
            }
            idPelajaran = p.getIdPelajaran();
            daftarKarakter.addAll(karakter);
            return;
        }
    }

    private void tampilkanSemuaSelesai() {
        txtJudul.setText("Semua pelajaran selesai");
        txtKarakter.setText("✓");
        txtPelafalan.setText("Hebat!");
        txtArti.setText("Kamu sudah menyelesaikan semua latihan.");
        txtCounter.setText("");
        progressLatihan.setProgress(100);
        txtPetunjuk.setText("");
        btnPeriksa.setText("Kembali ke Materi");
        btnPeriksa.setOnClickListener(v -> pindahTab(R.id.nav_materi));
    }

    // ---------- Tampilan karakter ----------

    private void tampilkanKarakter() {
        Materi m = daftarKarakter.get(indeks);
        int total = daftarKarakter.size();

        txtCounter.setText((indeks + 1) + "/" + total);
        progressLatihan.setProgress((indeks + 1) * 100 / total);
        txtJudul.setText("angka".equals(m.getKategori()) ? "Tulis angka ini" : "Tulis huruf ini");
        txtKarakter.setText(m.getKarakter());
        txtPelafalan.setText(m.getPelafalan());
        txtArti.setText(m.getArti());

        drawingView.hapus();
        drawingView.setKarakterPanduan(m.getKarakter());
        cardHasil.setVisibility(View.GONE);
        sudahBenar = false;
        btnPeriksa.setText("Periksa tulisanku");
    }

    private void ulangi() {
        drawingView.hapus();
        cardHasil.setVisibility(View.GONE);
    }

    private void togglePanduan() {
        boolean tampil = !drawingView.isPanduanTampil();
        drawingView.setPanduanTampil(tampil);
        btnPanduan.setText(tampil ? "Panduan aktif" : "Panduan mati");
    }

    // ---------- ML Kit: model dan pengenalan tulisan ----------

    private DigitalInkRecognitionModelIdentifier cariIdentifier() {
        String[] kandidatTag = {"ko-KR", "ko"};
        for (String tag : kandidatTag) {
            try {
                DigitalInkRecognitionModelIdentifier id =
                        DigitalInkRecognitionModelIdentifier.fromLanguageTag(tag);
                if (id != null) {
                    return id;
                }
            } catch (MlKitException e) {
                // coba tag berikutnya
            }
        }
        return null;
    }

    private void siapkanModel() {
        DigitalInkRecognitionModelIdentifier id = cariIdentifier();
        if (id == null) {
            txtPetunjuk.setText("Model bahasa Korea tidak tersedia.");
            return;
        }
        model = DigitalInkRecognitionModel.builder(id).build();
        recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build());

        RemoteModelManager manager = RemoteModelManager.getInstance();
        manager.isModelDownloaded(model).addOnSuccessListener(sudahAda -> {
            if (!isAdded()) return;
            if (sudahAda) {
                modelSiap = true;
                txtPetunjuk.setText("Tulis dengan jari pada kotak di atas.");
            } else {
                unduhModel(manager);
            }
        });
    }

    private void unduhModel(RemoteModelManager manager) {
        txtPetunjuk.setText("Mengunduh model tulisan Korea (±20 MB). Pastikan internet aktif...");
        manager.download(model, new DownloadConditions.Builder().build())
                .addOnSuccessListener(v -> {
                    if (!isAdded()) return;
                    modelSiap = true;
                    txtPetunjuk.setText("Model siap. Tulis dengan jari pada kotak di atas.");
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    txtPetunjuk.setText("Gagal mengunduh model. Periksa internet lalu buka ulang layar ini.");
                });
    }

    private void periksa() {
        if (!drawingView.adaGoresan()) {
            Toast.makeText(requireContext(), "Tulis dulu karakternya", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!modelSiap || recognizer == null) {
            Toast.makeText(requireContext(), "Model belum siap, tunggu unduhan selesai",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Ink ink = drawingView.buatInk();
        btnPeriksa.setText("Memeriksa...");

        recognizer.recognize(ink)
                .addOnSuccessListener(hasil -> {
                    if (!isAdded()) return;

                    String target = daftarKarakter.get(indeks).getKarakter();
                    List<RecognitionCandidate> kandidat = hasil.getCandidates();
                    boolean benar = false;
                    String terbaca = kandidat.isEmpty() ? "-" : kandidat.get(0).getText();

                    int batas = Math.min(5, kandidat.size());
                    for (int i = 0; i < batas; i++) {
                        if (target.equals(kandidat.get(i).getText().trim())) {
                            benar = true;
                            break;
                        }
                    }
                    tampilkanHasil(benar, terbaca, target);
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    btnPeriksa.setText("Periksa tulisanku");
                    Toast.makeText(requireContext(), "Gagal membaca tulisan, coba lagi",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void tampilkanHasil(boolean benar, String terbaca, String target) {
        cardHasil.setVisibility(View.VISIBLE);
        if (benar) {
            sudahBenar = true;
            cardHasil.setBackgroundResource(R.drawable.bg_tile_lime);
            txtHasilJudul.setText("Benar! 🎉");
            txtHasilDetail.setText("Tulisanmu terbaca sebagai " + target + ".");
            boolean terakhir = indeks >= daftarKarakter.size() - 1;
            btnPeriksa.setText(terakhir ? "Selesaikan pelajaran" : "Karakter berikutnya");
        } else {
            cardHasil.setBackgroundResource(R.drawable.bg_tile_peach);
            txtHasilJudul.setText("Coba lagi");
            txtHasilDetail.setText("Terbaca sebagai: " + terbaca + ". Targetnya: " + target
                    + ". Tekan Ulangi lalu tulis perlahan mengikuti panduan.");
            btnPeriksa.setText("Periksa tulisanku");
        }
    }

    // ---------- Lanjut ke karakter berikutnya ----------

    private void lanjut() {
        if (indeks >= daftarKarakter.size() - 1) {
            progres.tandaiSelesai(idPelajaran);
            Toast.makeText(requireContext(), "Pelajaran selesai!", Toast.LENGTH_LONG).show();
            pindahTab(R.id.nav_materi);
        } else {
            indeks++;
            tampilkanKarakter();
        }
    }

    private void pindahTab(int idMenu) {
        BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(idMenu);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (recognizer != null) {
            recognizer.close();
            recognizer = null;
        }
        if (suara != null) {
            suara.tutup();
            suara = null;
        }
    }
}