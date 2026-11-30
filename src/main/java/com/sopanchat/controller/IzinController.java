package com.sopanchat.controller;

import com.sopanchat.model.Mahasiswa;
import com.sopanchat.model.PengajuanIzin;
import com.sopanchat.service.AuthService;
import com.sopanchat.service.GeminiAiService;
import com.sopanchat.service.PerizinanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Set;

@Controller
public class IzinController {

    private final AuthService authService;
    private final PerizinanService perizinanService;
    private final GeminiAiService geminiAiService;

    public IzinController(AuthService authService,
                          PerizinanService perizinanService,
                          GeminiAiService geminiAiService) {
        this.authService = authService;
        this.perizinanService = perizinanService;
        this.geminiAiService = geminiAiService;
    }

    private Mahasiswa getLoggedMahasiswa(HttpSession session) {
        Long id = (Long) session.getAttribute("mahasiswaId");
        return id != null ? authService.findById(id) : null;
    }

    @GetMapping("/izin/sakit")
    public String formIzinSakit(HttpSession session, Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("activeMenu", "sakit");
        return "form-izin-sakit";
    }

    @PostMapping("/izin/sakit/awal")
    public String submitIzinSakitAwal(@RequestParam String keluhan,
                                      @RequestParam(required = false) String sesiMataKuliah,
                                      @RequestParam(required = false) String daftarDosenMatkul,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinSakitAwal(mhs, keluhan, sesiMataKuliah, daftarDosenMatkul);
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Draf pesan Izin Sakit berhasil dibuat!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Sakit");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/sakit";
        }
    }

    @PostMapping("/izin/sakit/klinik")
    public String submitIzinSuratKlinik(@RequestParam(value = "fileSurat", required = false) MultipartFile fileSurat,
                                        @RequestParam String namaPembinaTujuan,
                                        @RequestParam(required = false) String sesiMataKuliah,
                                        @RequestParam(required = false) String daftarDosenMatkul,
                                        @RequestParam(required = false) String manualNomor,
                                        @RequestParam(required = false) String manualDiagnosa,
                                        @RequestParam(required = false) String manualPeriode,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinSuratKlinik(
                    mhs, fileSurat, namaPembinaTujuan, sesiMataKuliah, daftarDosenMatkul,
                    manualNomor, manualDiagnosa, manualPeriode
            );
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Surat Keterangan Sakit Klinik Del berhasil diproses menjadi draf WhatsApp!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Sakit");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/sakit";
        }
    }

    @GetMapping("/izin/keluar")
    public String formIzinKeluar(HttpSession session, Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("activeMenu", "keluar");
        return "form-izin-keluar";
    }

    @PostMapping("/izin/keluar")
    public String submitIzinKeluar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rencanaBerangkat,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rencanaKembali,
                                   @RequestParam String keperluan,
                                   @RequestParam(required = false) String daftarMatkulTerdampak,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinKeluar(mhs, rencanaBerangkat, rencanaKembali, keperluan, daftarMatkulTerdampak);
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Draf pesan konfirmasi Izin Keluar (IK) berhasil dibuat!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Keluar (IK)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/keluar";
        }
    }

    @GetMapping("/izin/bermalam")
    public String formIzinBermalam(HttpSession session, Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("activeMenu", "bermalam");
        return "form-izin-bermalam";
    }

    @PostMapping("/izin/bermalam")
    public String submitIzinBermalam(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rencanaBerangkat,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rencanaKembali,
                                     @RequestParam String keperluan,
                                     @RequestParam String tempatTujuan,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinBermalam(mhs, rencanaBerangkat, rencanaKembali, keperluan, tempatTujuan);
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Draf pesan konfirmasi Izin Bermalam (IB) berhasil dibuat!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Bermalam (IB)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/bermalam";
        }
    }

    @GetMapping("/izin/kolaboratif")
    public String formIzinKolaboratif(HttpSession session, Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("activeMenu", "kolaboratif");
        return "form-izin-kolaboratif";
    }

    @PostMapping("/izin/kolaboratif")
    public String submitIzinKolaboratif(@RequestParam String namaKegiatan,
                                        @RequestParam String lokasiKolaboratif,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktuMulai,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktuSelesai,
                                        @RequestParam String keperluan,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinKolaboratif(mhs, namaKegiatan, lokasiKolaboratif, waktuMulai, waktuSelesai, keperluan);
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Draf pesan Izin Kolaboratif ke BAAK berhasil dibuat!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Kolaboratif");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/kolaboratif";
        }
    }

    @GetMapping("/izin/ruangan")
    public String formIzinRuangan(HttpSession session, Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("activeMenu", "ruangan");
        return "form-izin-ruangan";
    }

    @PostMapping("/izin/ruangan")
    public String submitIzinRuangan(@RequestParam String namaRuangan,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktuMulai,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktuSelesai,
                                    @RequestParam String keperluan,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        try {
            PengajuanIzin hasil = perizinanService.buatIzinRuangan(mhs, namaRuangan, waktuMulai, waktuSelesai, keperluan);
            redirectAttributes.addFlashAttribute("highlightId", hasil.getId());
            redirectAttributes.addFlashAttribute("success", "Draf pesan Izin Ruangan ke BAAK berhasil dibuat!");
            return "redirect:/riwayat?kategori=" + encodeKategori("Izin Ruangan");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
            return "redirect:/izin/ruangan";
        }
    }

    @GetMapping("/riwayat")
    public String halamanRiwayat(@RequestParam(defaultValue = "SEMUA") String kategori,
                                 HttpSession session,
                                 Model model) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";

        Set<String> kategoriValid = Set.of("SEMUA", "Izin Sakit", "Izin Keluar (IK)",
                "Izin Bermalam (IB)", "Izin Kolaboratif", "Izin Ruangan");
        if (!kategoriValid.contains(kategori)) {
            kategori = "SEMUA";
        }

        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("groupedRiwayat", perizinanService.getRiwayatDikelompokkan(mhs));
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("activeMenu", "riwayat");
        return "riwayat";
    }

    @PostMapping("/pesan/{id}/edit")
    public String editPesan(@PathVariable Long id,
                            @RequestParam String isiPesanGenerated,
                            @RequestParam(defaultValue = "SEMUA") String kategori,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        try {
            perizinanService.updateIsiDrafPesan(id, mhs.getId(), isiPesanGenerated);
            redirectAttributes.addFlashAttribute("success", "Draf pesan WhatsApp berhasil diperbarui.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/riwayat?kategori=" + encodeKategori(kategori);
    }

    @PostMapping("/izin/{id}/hapus")
    public String hapusIzin(@PathVariable Long id,
                            @RequestParam(defaultValue = "SEMUA") String kategori,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Mahasiswa mhs = getLoggedMahasiswa(session);
        if (mhs == null) return "redirect:/login";
        try {
            perizinanService.hapusPengajuanIzin(id, mhs.getId());
            redirectAttributes.addFlashAttribute("success", "Riwayat izin berhasil dihapus.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/riwayat?kategori=" + encodeKategori(kategori);
    }

    private static String encodeKategori(String kategori) {
        return java.net.URLEncoder.encode(kategori == null ? "SEMUA" : kategori, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static String pesanError(Exception e) {
        String pesan = e.getMessage();
        return (pesan == null || pesan.isBlank())
                ? "Terjadi kesalahan saat memproses permintaan. Silakan coba lagi."
                : pesan;
    }
}
