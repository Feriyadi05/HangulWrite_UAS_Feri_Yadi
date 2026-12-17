package com.hangulwrite.app;

public class Materi {

    private final int idMateri;
    private final int idPelajaran;
    private final String kategori;
    private final String judul;
    private final String karakter;
    private final String pelafalan;
    private final String arti;
    private final String urutanGoresan;

    public Materi(int idMateri, int idPelajaran, String kategori, String judul,
                  String karakter, String pelafalan, String arti, String urutanGoresan) {
        this.idMateri = idMateri;
        this.idPelajaran = idPelajaran;
        this.kategori = kategori;
        this.judul = judul;
        this.karakter = karakter;
        this.pelafalan = pelafalan;
        this.arti = arti;
        this.urutanGoresan = urutanGoresan;
    }

    public int getIdMateri() { return idMateri; }
    public int getIdPelajaran() { return idPelajaran; }
    public String getKategori() { return kategori; }
    public String getJudul() { return judul; }
    public String getKarakter() { return karakter; }
    public String getPelafalan() { return pelafalan; }
    public String getArti() { return arti; }
    public String getUrutanGoresan() { return urutanGoresan; }
}