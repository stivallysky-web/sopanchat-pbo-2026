package com.sopanchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Entity
@Table(name = "izin_kolaboratif")
public class IzinKolaboratif extends PengajuanIzin {

    private String namaKegiatan;
    private String lokasiKolaboratif;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;

    @Override
    public List<String> tentukanDaftarPenerima() {
        return List.of("BAAK Institut Teknologi Del");
    }

    @Override
    public String bangunKonteksSpesifik() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        return String.format(
            "Jenis: Permohonan Izin Kolaboratif CIS IT Del.\n" +
            "Nama Kegiatan / Acara: %s\n" +
            "Keperluan Kolaboratif: %s\n" +
            "Lokasi / Area: %s\n" +
            "Waktu Pelaksanaan: %s s/d %s\n" +
            "Instruksi Konteks: Mahasiswa (sebagai perwakilan kelas atau panitia) memohon persetujuan Izin Kolaboratif kepada pihak BAAK IT Del.",
            namaKegiatan,
            getKeperluan(),
            lokasiKolaboratif,
            waktuMulai != null ? waktuMulai.format(fmt) : "-",
            waktuSelesai != null ? waktuSelesai.format(fmt) : "-"
        );
    }

    @Override
    public String getJenisIzinLabel() { return "Izin Kolaboratif"; }

    @Override
    public String getKategoriKode() { return "KOLABORATIF"; }

    public String getNamaKegiatan() { return namaKegiatan; }
    public void setNamaKegiatan(String namaKegiatan) { this.namaKegiatan = namaKegiatan; }
    public String getLokasiKolaboratif() { return lokasiKolaboratif; }
    public void setLokasiKolaboratif(String lokasiKolaboratif) { this.lokasiKolaboratif = lokasiKolaboratif; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }

    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) {
        if (waktuMulai != null && waktuSelesai != null && waktuSelesai.isBefore(waktuMulai)) {
            throw new IllegalArgumentException("Waktu selesai kolaboratif tidak boleh sebelum waktu mulai.");
        }
        this.waktuSelesai = waktuSelesai;
    }
}
