package com.sopanchat.model;

import jakarta.persistence.*;

@Entity
@Table(name = "draf_pesan_wa")
public class DrafPesanWA implements FormatableMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tujuanPenerima;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String isiPesanGenerated;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pengajuan_izin_id")
    private PengajuanIzin pengajuanIzin;

    public DrafPesanWA() {}

    public DrafPesanWA(String tujuanPenerima, String isiPesanGenerated, PengajuanIzin pengajuanIzin) {
        this.tujuanPenerima = tujuanPenerima;
        this.isiPesanGenerated = isiPesanGenerated;
        this.pengajuanIzin = pengajuanIzin;
    }

    @Override
    public String formatSiapSalin() {
        return isiPesanGenerated == null ? "" : isiPesanGenerated.trim();
    }

    @Override
    public String getRingkasanTujuan() {
        return "WhatsApp ke: " + tujuanPenerima;
    }

    public Long getId() { return id; }
    public String getTujuanPenerima() { return tujuanPenerima; }
    public void setTujuanPenerima(String tujuanPenerima) { this.tujuanPenerima = tujuanPenerima; }
    public String getIsiPesanGenerated() { return isiPesanGenerated; }
    public void setIsiPesanGenerated(String isiPesanGenerated) { this.isiPesanGenerated = isiPesanGenerated; }
    public PengajuanIzin getPengajuanIzin() { return pengajuanIzin; }
    public void setPengajuanIzin(PengajuanIzin pengajuanIzin) { this.pengajuanIzin = pengajuanIzin; }
}
