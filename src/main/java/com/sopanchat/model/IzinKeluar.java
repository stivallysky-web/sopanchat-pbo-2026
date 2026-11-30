package com.sopanchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "izin_keluar")
public class IzinKeluar extends PengajuanIzin {

    private LocalDateTime rencanaBerangkat;
    private LocalDateTime rencanaKembali;
    private String daftarMatkulTerdampak;

    @Override
    public List<String> tentukanDaftarPenerima() {
        List<String> penerima = new ArrayList<>();
        penerima.add(getMahasiswa().getKontakAsramaUtama());
        if (getMahasiswa().getNamaDosenWali() != null && !getMahasiswa().getNamaDosenWali().isBlank()) {
            penerima.add("Dosen Wali (" + getMahasiswa().getNamaDosenWali() + ")");
        }
        if (daftarMatkulTerdampak != null && !daftarMatkulTerdampak.isBlank()) {
            penerima.add("Dosen/TA Mata Kuliah Terdampak (" + daftarMatkulTerdampak + ")");
        }
        return penerima;
    }

    @Override
    public String bangunKonteksSpesifik() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        return String.format(
            "Jenis: Konfirmasi Pengajuan Izin Keluar (IK) di CIS IT Del.\n" +
            "Keperluan IK: %s\n" +
            "Rencana Berangkat: %s\n" +
            "Rencana Kembali: %s\n" +
            "Mata Kuliah Terdampak: %s\n" +
            "Instruksi Konteks: Mahasiswa telah mengajukan request Izin Keluar (IK) melalui CIS IT Del dan memohon persetujuan (approval) sesuai wewenang penerima.",
            getKeperluan(),
            rencanaBerangkat != null ? rencanaBerangkat.format(fmt) : "-",
            rencanaKembali != null ? rencanaKembali.format(fmt) : "-",
            (daftarMatkulTerdampak == null || daftarMatkulTerdampak.isBlank()) ? "Tidak ada mata kuliah terdampak" : daftarMatkulTerdampak
        );
    }

    @Override
    public String getJenisIzinLabel() { return "Izin Keluar (IK)"; }

    @Override
    public String getKategoriKode() { return "KELUAR"; }

    public LocalDateTime getRencanaBerangkat() { return rencanaBerangkat; }
    public void setRencanaBerangkat(LocalDateTime rencanaBerangkat) { this.rencanaBerangkat = rencanaBerangkat; }

    public LocalDateTime getRencanaKembali() { return rencanaKembali; }
    public void setRencanaKembali(LocalDateTime rencanaKembali) {
        if (rencanaBerangkat != null && rencanaKembali != null && rencanaKembali.isBefore(rencanaBerangkat)) {
            throw new IllegalArgumentException("Rencana kembali tidak boleh lebih awal dari rencana berangkat.");
        }
        this.rencanaKembali = rencanaKembali;
    }

    public String getDaftarMatkulTerdampak() { return daftarMatkulTerdampak; }
    public void setDaftarMatkulTerdampak(String daftarMatkulTerdampak) { this.daftarMatkulTerdampak = daftarMatkulTerdampak; }
}
