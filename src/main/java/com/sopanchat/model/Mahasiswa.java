package com.sopanchat.model;

import jakarta.persistence.*;

@Entity
@Table(name = "mahasiswa")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_mahasiswa", discriminatorType = DiscriminatorType.STRING)
public abstract class Mahasiswa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String nim;

    @Column(nullable = false)
    private String namaLengkap;

    @Column(nullable = false)
    private String password;

    private String prodi;
    private String kelas;
    private String namaAsrama;
    private String nomorKamar;
    private String namaDosenWali;

    public abstract String getKontakAsramaUtama();
    public abstract String getKategoriMahasiswa();
    public abstract boolean isMaba();

    public String getIdentitasLengkap() {
        return String.format("%s (%s) - %s / Kelas %s - Asrama %s Kamar %s",
                namaLengkap, nim, prodi, kelas, namaAsrama, nomorKamar);
    }

    public Long getId() { return id; }

    public String getNim() { return nim; }
    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM mahasiswa tidak boleh kosong.");
        }
        this.nim = nim.trim();
    }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.isBlank()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }

    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    public String getNamaAsrama() { return namaAsrama; }
    public void setNamaAsrama(String namaAsrama) { this.namaAsrama = namaAsrama; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public String getNamaDosenWali() { return namaDosenWali; }
    public void setNamaDosenWali(String namaDosenWali) { this.namaDosenWali = namaDosenWali; }
}
