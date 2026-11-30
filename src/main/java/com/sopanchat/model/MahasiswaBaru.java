package com.sopanchat.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MABA")
public class MahasiswaBaru extends Mahasiswa {

    private String namaAbangKakakAsuh;

    @Override
    public String getKontakAsramaUtama() {
        String nama = (namaAbangKakakAsuh == null || namaAbangKakakAsuh.isBlank())
                ? "Abang/Kakak Asuh" : namaAbangKakakAsuh;
        return "Abang/Kakak Asuh (" + nama + ")";
    }

    @Override
    public String getKategoriMahasiswa() {
        return "MABA (Tingkat 1 - Asrama Dalam)";
    }

    @Override
    public boolean isMaba() {
        return true;
    }

    public String getNamaAbangKakakAsuh() { return namaAbangKakakAsuh; }
    public void setNamaAbangKakakAsuh(String namaAbangKakakAsuh) {
        this.namaAbangKakakAsuh = namaAbangKakakAsuh;
    }
}
