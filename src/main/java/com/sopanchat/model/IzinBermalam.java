package com.sopanchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "izin_bermalam")
public class IzinBermalam extends PengajuanIzin {

    private LocalDateTime rencanaBerangkat;
    private LocalDateTime rencanaKembali;
    private String tempatTujuan;

    @Override
    public List<String> tentukanDaftarPenerima() {
        List<String> penerima = new ArrayList<>();
        penerima.add(getMahasiswa().getKontakAsramaUtama());
        if (getMahasiswa().getNamaDosenWali() != null && !getMahasiswa().getNamaDosenWali().isBlank()) {
            penerima.add("Dosen Wali (" + getMahasiswa().getNamaDosenWali() + ")");
        }
        return penerima;
    }

    @Override
    public String bangunKonteksSpesifik() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        return String.format(
            "Jenis: Konfirmasi Pengajuan Izin Bermalam (IB) di CIS IT Del.\n" +
            "Keperluan IB: %s\n" +
            "Tempat Tujuan: %s\n" +
            "Rencana Berangkat: %s\n" +
            "Rencana Kembali: %s\n" +
            "Instruksi Konteks: Mahasiswa telah mengisi form Izin Bermalam (IB) di CIS IT Del dan memohon persetujuan dari pihak Asrama/Kakak Asuh serta Dosen Wali.",
            getKeperluan(),
            tempatTujuan,
            rencanaBerangkat != null ? rencanaBerangkat.format(fmt) : "-",
            rencanaKembali != null ? rencanaKembali.format(fmt) : "-"
        );
    }

    @Override
    public String getJenisIzinLabel() { return "Izin Bermalam (IB)"; }

    @Override
    public String getKategoriKode() { return "BERMALAM"; }

    public LocalDateTime getRencanaBerangkat() { return rencanaBerangkat; }
    public void setRencanaBerangkat(LocalDateTime rencanaBerangkat) { this.rencanaBerangkat = rencanaBerangkat; }

    public LocalDateTime getRencanaKembali() { return rencanaKembali; }
    public void setRencanaKembali(LocalDateTime rencanaKembali) {
        if (rencanaBerangkat != null && rencanaKembali != null && rencanaKembali.isBefore(rencanaBerangkat)) {
            throw new IllegalArgumentException("Rencana kembali IB tidak boleh sebelum rencana berangkat.");
        }
        this.rencanaKembali = rencanaKembali;
    }

    public String getTempatTujuan() { return tempatTujuan; }
    public void setTempatTujuan(String tempatTujuan) { this.tempatTujuan = tempatTujuan; }
}
