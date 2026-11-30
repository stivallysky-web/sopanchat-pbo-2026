package com.sopanchat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "izin_sakit")
public class IzinSakit extends PengajuanIzin {

    private String sesiMataKuliah;
    private String daftarDosenMatkul;

    private boolean adaSuratKlinik = false;
    private String nomorSuratKlinik;

    @Column(columnDefinition = "TEXT")
    private String diagnosaMedis;

    private String periodeIstirahat;
    private String namaPembinaTujuanKlinik;

    @Override
    public List<String> tentukanDaftarPenerima() {
        List<String> penerima = new ArrayList<>();
        if (adaSuratKlinik) {
            String pembina = (namaPembinaTujuanKlinik != null && !namaPembinaTujuanKlinik.isBlank())
                    ? namaPembinaTujuanKlinik : "Bapak/Ibu Pembina Asrama";
            penerima.add("Pembina Asrama (" + pembina + ")");
        } else {
            penerima.add(getMahasiswa().getKontakAsramaUtama());
        }
        if (daftarDosenMatkul != null && !daftarDosenMatkul.isBlank()) {
            penerima.add("Dosen Pengampu Mata Kuliah (" + daftarDosenMatkul + ")");
        }
        return penerima;
    }

    @Override
    public String bangunKonteksSpesifik() {
        if (adaSuratKlinik) {
            return String.format(
                "Jenis: Tindak Lanjut Surat Keterangan Sakit dari Klinik IT Del.\n" +
                "Nomor Surat Klinik: %s\n" +
                "Diagnosa Medis: %s\n" +
                "Periode Istirahat Resmi: %s\n" +
                "Sesi Perkuliahan Terdampak: %s\n" +
                "Instruksi Konteks: Mahasiswa melampirkan bukti Surat Keterangan Sakit resmi dari Klinik Del dan memohon izin istirahat di kamar asrama / izin tidak mengikuti perkuliahan sesuai periode surat.",
                nomorSuratKlinik != null ? nomorSuratKlinik : "-",
                diagnosaMedis != null ? diagnosaMedis : getKeperluan(),
                periodeIstirahat != null ? periodeIstirahat : "Sesuai surat klinik",
                (sesiMataKuliah == null || sesiMataKuliah.isBlank()) ? "-" : sesiMataKuliah
            );
        }
        return String.format(
            "Jenis: Pemberitahuan Izin Sakit Awal (Belum ke Klinik / Menuju Klinik Del).\n" +
            "Keluhan / Gejala: %s\n" +
            "Sesi Perkuliahan Hari Ini: %s\n" +
            "Instruksi Konteks: Jika penerima adalah Abang/Kakak Asuh (untuk MABA), mohon bantuan untuk meneruskan laporan ke Pembina Asrama dan memfasilitasi pengantaran ke Klinik Del. Jika penerima Pembina Asrama atau Dosen, sampaikan pemberitahuan kondisi sakit dengan sopan.",
            getKeperluan(),
            (sesiMataKuliah == null || sesiMataKuliah.isBlank()) ? "-" : sesiMataKuliah
        );
    }

    @Override
    public String getJenisIzinLabel() {
        return adaSuratKlinik ? "Izin Sakit (Surat Klinik Del)" : "Izin Sakit";
    }

    @Override
    public String getKategoriKode() {
        return "SAKIT";
    }

    public String getSesiMataKuliah() { return sesiMataKuliah; }
    public void setSesiMataKuliah(String sesiMataKuliah) { this.sesiMataKuliah = sesiMataKuliah; }
    public String getDaftarDosenMatkul() { return daftarDosenMatkul; }
    public void setDaftarDosenMatkul(String daftarDosenMatkul) { this.daftarDosenMatkul = daftarDosenMatkul; }
    public boolean isAdaSuratKlinik() { return adaSuratKlinik; }
    public void setAdaSuratKlinik(boolean adaSuratKlinik) { this.adaSuratKlinik = adaSuratKlinik; }
    public String getNomorSuratKlinik() { return nomorSuratKlinik; }
    public void setNomorSuratKlinik(String nomorSuratKlinik) { this.nomorSuratKlinik = nomorSuratKlinik; }
    public String getDiagnosaMedis() { return diagnosaMedis; }
    public void setDiagnosaMedis(String diagnosaMedis) { this.diagnosaMedis = diagnosaMedis; }
    public String getPeriodeIstirahat() { return periodeIstirahat; }
    public void setPeriodeIstirahat(String periodeIstirahat) { this.periodeIstirahat = periodeIstirahat; }
    public String getNamaPembinaTujuanKlinik() { return namaPembinaTujuanKlinik; }
    public void setNamaPembinaTujuanKlinik(String namaPembinaTujuanKlinik) { this.namaPembinaTujuanKlinik = namaPembinaTujuanKlinik; }
}
