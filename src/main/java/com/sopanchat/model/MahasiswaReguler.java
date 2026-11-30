package com.sopanchat.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("REGULER")
public class MahasiswaReguler extends Mahasiswa {

    private String namaPembinaAsrama;

    @Override
    public String getKontakAsramaUtama() {
        String nama = (namaPembinaAsrama == null || namaPembinaAsrama.isBlank())
                ? "Bapak/Ibu Pembina Asrama" : namaPembinaAsrama;
        return "Pembina Asrama (" + nama + ")";
    }

    @Override
    public String getKategoriMahasiswa() {
        return "Mahasiswa Reguler (Tingkat 2 - 4)";
    }

    @Override
    public boolean isMaba() {
        return false;
    }

    public String getNamaPembinaAsrama() { return namaPembinaAsrama; }
    public void setNamaPembinaAsrama(String namaPembinaAsrama) {
        this.namaPembinaAsrama = namaPembinaAsrama;
    }
}
