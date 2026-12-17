package com.hangulwrite.app;

public class Pelajaran {

    private final int idPelajaran;
    private final String kelompok;
    private final String judul;
    private final int urutan;
    private final int jumlahTahap;

    public Pelajaran(int idPelajaran, String kelompok, String judul, int urutan, int jumlahTahap) {
        this.idPelajaran = idPelajaran;
        this.kelompok = kelompok;
        this.judul = judul;
        this.urutan = urutan;
        this.jumlahTahap = jumlahTahap;
    }

    public int getIdPelajaran() { return idPelajaran; }
    public String getKelompok() { return kelompok; }
    public String getJudul() { return judul; }
    public int getUrutan() { return urutan; }
    public int getJumlahTahap() { return jumlahTahap; }
}