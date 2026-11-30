package com.sopanchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Entity
@Table(name = "izin_ruangan")
public class IzinRuangan extends PengajuanIzin {

    private String namaRuangan;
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
            "Jenis: Permohonan Izin Peminjaman Ruangan CIS IT Del.\n" +
            "Ruangan yang Diajukan: %s\n" +
            "Keperluan Peminjaman: %s\n" +
            "Waktu Peminjaman: %s s/d %s\n" +
            "Instruksi Konteks: Mahasiswa (perwakilan kelas/panitia) memohon persetujuan peminjaman ruangan kepada BAAK IT Del sesuai pengajuan di CIS.",
            namaRuangan,
            getKeperluan(),
            waktuMulai != null ? waktuMulai.format(fmt) : "-",
            waktuSelesai != null ? waktuSelesai.format(fmt) : "-"
        );
    }

    @Override
    public String getJenisIzinLabel() { return "Izin Ruangan"; }

    @Override
    public String getKategoriKode() { return "RUANGAN"; }

    public String getNamaRuangan() { return namaRuangan; }
    public void setNamaRuangan(String namaRuangan) { this.namaRuangan = namaRuangan; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }

    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) {
        if (waktuMulai != null && waktuSelesai != null && waktuSelesai.isBefore(waktuMulai)) {
            throw new IllegalArgumentException("Waktu selesai peminjaman tidak boleh sebelum waktu mulai.");
        }
        this.waktuSelesai = waktuSelesai;
    }
}
