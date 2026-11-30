package com.sopanchat.service;

import com.sopanchat.dto.HasilEkstraksiKlinikDTO;
import com.sopanchat.model.*;
import com.sopanchat.repository.DrafPesanWARepository;
import com.sopanchat.repository.PengajuanIzinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PerizinanService {

    private static final String[] KATEGORI = {
            "Izin Sakit", "Izin Keluar (IK)", "Izin Bermalam (IB)", "Izin Kolaboratif", "Izin Ruangan"
    };

    private final PengajuanIzinRepository pengajuanIzinRepository;
    private final DrafPesanWARepository drafPesanWARepository;
    private final GeminiAiService geminiAiService;

    public PerizinanService(PengajuanIzinRepository pengajuanIzinRepository,
                            DrafPesanWARepository drafPesanWARepository,
                            GeminiAiService geminiAiService) {
        this.pengajuanIzinRepository = pengajuanIzinRepository;
        this.drafPesanWARepository = drafPesanWARepository;
        this.geminiAiService = geminiAiService;
    }

    @Transactional
    public PengajuanIzin prosesDanSimpanIzin(PengajuanIzin izin, Mahasiswa mahasiswa) {
        izin.setMahasiswa(mahasiswa);
        izin.setSumberGenerator(geminiAiService.isApiKeyConfigured() ? "GEMINI_AI" : "TEMPLATE_FALLBACK");

        List<String> daftarPenerima = izin.tentukanDaftarPenerima();
        if (daftarPenerima.isEmpty()) {
            throw new IllegalStateException("Tidak ada penerima pesan yang dapat ditentukan untuk izin ini.");
        }

        for (String penerima : daftarPenerima) {
            String teksPesan = geminiAiService.generatePesanWhatsApp(izin, penerima);
            if (teksPesan == null || teksPesan.isBlank()) {
                teksPesan = geminiAiService.generateFallbackTemplate(izin, penerima);
            }
            DrafPesanWA draf = new DrafPesanWA(penerima, teksPesan.trim(), izin);
            izin.tambahDrafPesan(draf);
        }

        return pengajuanIzinRepository.save(izin);
    }

    @Transactional
    public IzinSakit buatIzinSakitAwal(Mahasiswa mhs, String keluhan, String sesiMatkul, String dosenMatkul) {
        IzinSakit izin = new IzinSakit();
        izin.setKeperluan(keluhan);
        izin.setSesiMataKuliah(trimToNull(sesiMatkul));
        izin.setDaftarDosenMatkul(trimToNull(dosenMatkul));
        izin.setAdaSuratKlinik(false);
        return (IzinSakit) prosesDanSimpanIzin(izin, mhs);
    }

    @Transactional
    public IzinSakit buatIzinSuratKlinik(Mahasiswa mhs, MultipartFile fileSurat, String namaPembinaTujuan,
                                         String sesiMatkul, String dosenMatkul,
                                         String manualNomor, String manualDiagnosa, String manualPeriode) {
        if (namaPembinaTujuan == null || namaPembinaTujuan.isBlank()) {
            throw new IllegalArgumentException("Nama Pembina Asrama tujuan wajib diisi.");
        }

        boolean adaFile = fileSurat != null && !fileSurat.isEmpty();
        boolean adaDataManual = !isBlank(manualNomor) || !isBlank(manualDiagnosa) || !isBlank(manualPeriode);
        if (!adaFile && !adaDataManual) {
            throw new IllegalArgumentException("Unggah Surat Keterangan Sakit atau isi minimal satu data manual surat klinik.");
        }

        HasilEkstraksiKlinikDTO hasil = geminiAiService.ekstrakSuratKlinik(fileSurat);

        String nomor = !isBlank(manualNomor) ? manualNomor.trim() : hasil.getNomorSurat();
        String diagnosa = !isBlank(manualDiagnosa) ? manualDiagnosa.trim() : hasil.getDiagnosa();
        String periode = !isBlank(manualPeriode) ? manualPeriode.trim() : hasil.getPeriodeIstirahat();

        IzinSakit izin = new IzinSakit();
        izin.setKeperluan("Tindak lanjut Surat Keterangan Sakit Klinik Del (" + diagnosa + ")");
        izin.setAdaSuratKlinik(true);
        izin.setNomorSuratKlinik(nomor);
        izin.setDiagnosaMedis(diagnosa);
        izin.setPeriodeIstirahat(periode);
        izin.setNamaPembinaTujuanKlinik(namaPembinaTujuan.trim());
        izin.setSesiMataKuliah(trimToNull(sesiMatkul));
        izin.setDaftarDosenMatkul(trimToNull(dosenMatkul));

        return (IzinSakit) prosesDanSimpanIzin(izin, mhs);
    }

    @Transactional
    public IzinKeluar buatIzinKeluar(Mahasiswa mhs, LocalDateTime berangkat, LocalDateTime kembali,
                                     String keperluan, String matkulTerdampak) {
        IzinKeluar ik = new IzinKeluar();
        ik.setRencanaBerangkat(wajibWaktu(berangkat, "Rencana berangkat"));
        ik.setRencanaKembali(wajibWaktu(kembali, "Rencana kembali"));
        ik.setKeperluan(keperluan);
        ik.setDaftarMatkulTerdampak(trimToNull(matkulTerdampak));
        return (IzinKeluar) prosesDanSimpanIzin(ik, mhs);
    }

    @Transactional
    public IzinBermalam buatIzinBermalam(Mahasiswa mhs, LocalDateTime berangkat, LocalDateTime kembali,
                                         String keperluan, String tempatTujuan) {
        IzinBermalam ib = new IzinBermalam();
        ib.setRencanaBerangkat(wajibWaktu(berangkat, "Rencana berangkat"));
        ib.setRencanaKembali(wajibWaktu(kembali, "Rencana kembali"));
        ib.setKeperluan(keperluan);
        ib.setTempatTujuan(wajibIsi(tempatTujuan, "Tempat tujuan"));
        return (IzinBermalam) prosesDanSimpanIzin(ib, mhs);
    }

    @Transactional
    public IzinKolaboratif buatIzinKolaboratif(Mahasiswa mhs, String namaKegiatan, String lokasi,
                                               LocalDateTime mulai, LocalDateTime selesai, String keperluan) {
        IzinKolaboratif ikol = new IzinKolaboratif();
        ikol.setNamaKegiatan(wajibIsi(namaKegiatan, "Nama kegiatan"));
        ikol.setLokasiKolaboratif(wajibIsi(lokasi, "Lokasi kolaboratif"));
        ikol.setWaktuMulai(wajibWaktu(mulai, "Waktu mulai"));
        ikol.setWaktuSelesai(wajibWaktu(selesai, "Waktu selesai"));
        ikol.setKeperluan(keperluan);
        return (IzinKolaboratif) prosesDanSimpanIzin(ikol, mhs);
    }

    @Transactional
    public IzinRuangan buatIzinRuangan(Mahasiswa mhs, String namaRuangan,
                                       LocalDateTime mulai, LocalDateTime selesai, String keperluan) {
        IzinRuangan ir = new IzinRuangan();
        ir.setNamaRuangan(wajibIsi(namaRuangan, "Nama ruangan"));
        ir.setWaktuMulai(wajibWaktu(mulai, "Waktu mulai"));
        ir.setWaktuSelesai(wajibWaktu(selesai, "Waktu selesai"));
        ir.setKeperluan(keperluan);
        return (IzinRuangan) prosesDanSimpanIzin(ir, mhs);
    }

    @Transactional(readOnly = true)
    public List<PengajuanIzin> getSemuaRiwayat(Mahasiswa mhs) {
        return pengajuanIzinRepository.findByMahasiswaOrderByCreatedAtDesc(mhs);
    }

    @Transactional(readOnly = true)
    public Map<String, List<PengajuanIzin>> getRiwayatDikelompokkan(Mahasiswa mhs) {
        List<PengajuanIzin> semua = getSemuaRiwayat(mhs);
        Map<String, List<PengajuanIzin>> grouped = new LinkedHashMap<>();
        grouped.put("Izin Sakit", filterKategori(semua, "SAKIT"));
        grouped.put("Izin Keluar (IK)", filterKategori(semua, "KELUAR"));
        grouped.put("Izin Bermalam (IB)", filterKategori(semua, "BERMALAM"));
        grouped.put("Izin Kolaboratif", filterKategori(semua, "KOLABORATIF"));
        grouped.put("Izin Ruangan", filterKategori(semua, "RUANGAN"));
        return grouped;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getJumlahPerKategori(Mahasiswa mhs) {
        List<PengajuanIzin> semua = getSemuaRiwayat(mhs);
        Map<String, Long> jumlah = new LinkedHashMap<>();
        for (String kategori : KATEGORI) {
            String kode = kodeKategori(kategori);
            jumlah.put(kategori, semua.stream().filter(i -> kode.equals(i.getKategoriKode())).count());
        }
        return jumlah;
    }

    @Transactional
    public void updateIsiDrafPesan(Long drafId, Long mahasiswaId, String isiBaru) {
        if (isiBaru == null || isiBaru.isBlank()) {
            throw new IllegalArgumentException("Isi pesan tidak boleh kosong.");
        }
        DrafPesanWA draf = drafPesanWARepository
                .findByIdAndPengajuanIzinMahasiswaId(drafId, mahasiswaId)
                .orElseThrow(() -> new IllegalArgumentException("Draf pesan tidak ditemukan atau bukan milik Anda."));
        draf.setIsiPesanGenerated(isiBaru.trim());
        drafPesanWARepository.save(draf);
    }

    @Transactional
    public void hapusPengajuanIzin(Long izinId, Long mahasiswaId) {
        PengajuanIzin izin = pengajuanIzinRepository
                .findByIdAndMahasiswaId(izinId, mahasiswaId)
                .orElseThrow(() -> new IllegalArgumentException("Riwayat izin tidak ditemukan atau bukan milik Anda."));
        pengajuanIzinRepository.delete(izin);
    }

    private static List<PengajuanIzin> filterKategori(List<PengajuanIzin> semua, String kode) {
        return semua.stream().filter(i -> kode.equals(i.getKategoriKode())).collect(Collectors.toList());
    }

    private static String kodeKategori(String kategori) {
        return switch (kategori) {
            case "Izin Sakit" -> "SAKIT";
            case "Izin Keluar (IK)" -> "KELUAR";
            case "Izin Bermalam (IB)" -> "BERMALAM";
            case "Izin Kolaboratif" -> "KOLABORATIF";
            case "Izin Ruangan" -> "RUANGAN";
            default -> "";
        };
    }

    private static LocalDateTime wajibWaktu(LocalDateTime value, String label) {
        if (value == null) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return value;
    }

    private static String wajibIsi(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return value.trim();
    }

    private static String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
