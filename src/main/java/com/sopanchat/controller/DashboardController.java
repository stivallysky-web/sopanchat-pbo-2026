package com.sopanchat.controller;

import com.sopanchat.model.Mahasiswa;
import com.sopanchat.model.PengajuanIzin;
import com.sopanchat.service.AuthService;
import com.sopanchat.service.GeminiAiService;
import com.sopanchat.service.PerizinanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final AuthService authService;
    private final PerizinanService perizinanService;
    private final GeminiAiService geminiAiService;

    public DashboardController(AuthService authService,
                               PerizinanService perizinanService,
                               GeminiAiService geminiAiService) {
        this.authService = authService;
        this.perizinanService = perizinanService;
        this.geminiAiService = geminiAiService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        Long mhsId = (Long) session.getAttribute("mahasiswaId");
        if (mhsId == null) return "redirect:/login";

        Mahasiswa mhs = authService.findById(mhsId);
        if (mhs == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<PengajuanIzin> riwayat = perizinanService.getSemuaRiwayat(mhs);
        Map<String, Long> jumlahPerKategori = perizinanService.getJumlahPerKategori(mhs);

        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("riwayatTerbaru", riwayat.stream().limit(4).toList());
        model.addAttribute("totalIzin", riwayat.size());
        model.addAttribute("jumlahPerKategori", jumlahPerKategori);
        model.addAttribute("aiActive", geminiAiService.isApiKeyConfigured());
        model.addAttribute("sapaan", sapaanWaktu());
        model.addAttribute("activeMenu", "dashboard");
        return "dashboard";
    }

    private static String sapaanWaktu() {
        int jam = LocalTime.now().getHour();
        if (jam < 11) return "Selamat pagi";
        if (jam < 15) return "Selamat siang";
        if (jam < 18) return "Selamat sore";
        return "Selamat malam";
    }
}
