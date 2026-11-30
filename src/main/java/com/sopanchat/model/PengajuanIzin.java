package com.sopanchat.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pengajuan_izin")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class PengajuanIzin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mahasiswa_id", nullable = false)
    private Mahasiswa mahasiswa;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String keperluan;

    private LocalDateTime createdAt = LocalDateTime.now();

    private String sumberGenerator;

    @OneToMany(mappedBy = "pengajuanIzin", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DrafPesanWA> daftarPesan = new ArrayList<>();

    public abstract List<String> tentukanDaftarPenerima();
    public abstract String bangunKonteksSpesifik();
    public abstract String getJenisIzinLabel();
    public abstract String getKategoriKode();

    public void tambahDrafPesan(DrafPesanWA pesan) {
        daftarPesan.add(pesan);
        pesan.setPengajuanIzin(this);
    }

    public Long getId() { return id; }
    public Mahasiswa getMahasiswa() { return mahasiswa; }
    public void setMahasiswa(Mahasiswa mahasiswa) { this.mahasiswa = mahasiswa; }
    public String getKeperluan() { return keperluan; }
    public void setKeperluan(String keperluan) {
        if (keperluan == null || keperluan.isBlank()) {
            throw new IllegalArgumentException("Keperluan / alasan izin wajib diisi.");
        }
        this.keperluan = keperluan.trim();
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getSumberGenerator() { return sumberGenerator; }
    public void setSumberGenerator(String sumberGenerator) { this.sumberGenerator = sumberGenerator; }
    public List<DrafPesanWA> getDaftarPesan() { return daftarPesan; }
}
