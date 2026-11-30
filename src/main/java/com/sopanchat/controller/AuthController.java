package com.sopanchat.controller;

import com.sopanchat.model.Mahasiswa;
import com.sopanchat.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("mahasiswaId") != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String nim,
                          @RequestParam String password,
                          HttpServletRequest request,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            Mahasiswa mhs = authService.login(nim, password);
            // Cegah session fixation: ID sesi diganti setelah autentikasi berhasil.
            request.changeSessionId();
            session.setAttribute("mahasiswaId", mhs.getId());
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("nimTerakhir", nim);
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("mahasiswaId") != null) {
            return "redirect:/dashboard";
        }
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String tipeMahasiswa,
                             @RequestParam String nim,
                             @RequestParam String namaLengkap,
                             @RequestParam String password,
                             @RequestParam String konfirmasiPassword,
                             @RequestParam String prodi,
                             @RequestParam String kelas,
                             @RequestParam String namaAsrama,
                             @RequestParam String nomorKamar,
                             @RequestParam(required = false) String namaDosenWali,
                             @RequestParam String namaKontakAsrama,
                             HttpServletRequest request,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            if (!password.equals(konfirmasiPassword)) {
                throw new IllegalArgumentException("Konfirmasi password tidak sama dengan password.");
            }
            Mahasiswa mhs = authService.register(
                    tipeMahasiswa, nim, namaLengkap, password,
                    prodi, kelas, namaAsrama, nomorKamar, namaDosenWali, namaKontakAsrama
            );
            request.changeSessionId();
            session.setAttribute("mahasiswaId", mhs.getId());
            redirectAttributes.addFlashAttribute("success", "Registrasi berhasil! Selamat datang di SopanChat IT Del.");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("formNim", nim);
            redirectAttributes.addFlashAttribute("formNama", namaLengkap);
            redirectAttributes.addFlashAttribute("formProdi", prodi);
            redirectAttributes.addFlashAttribute("formKelas", kelas);
            redirectAttributes.addFlashAttribute("formAsrama", namaAsrama);
            redirectAttributes.addFlashAttribute("formKamar", nomorKamar);
            redirectAttributes.addFlashAttribute("formKontak", namaKontakAsrama);
            redirectAttributes.addFlashAttribute("formDosenWali", namaDosenWali);
            return "redirect:/register";
        }
    }

    @GetMapping("/profil")
    public String profilPage(HttpSession session, Model model) {
        Long mhsId = (Long) session.getAttribute("mahasiswaId");
        if (mhsId == null) return "redirect:/login";

        Mahasiswa mhs = authService.findById(mhsId);
        if (mhs == null) {
            session.invalidate();
            return "redirect:/login";
        }
        model.addAttribute("mahasiswa", mhs);
        model.addAttribute("activeMenu", "profil");
        return "profil";
    }

    @PostMapping("/profil")
    public String updateProfil(@RequestParam String prodi,
                               @RequestParam String kelas,
                               @RequestParam String namaAsrama,
                               @RequestParam String nomorKamar,
                               @RequestParam(required = false) String namaDosenWali,
                               @RequestParam String namaKontakAsrama,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Long mhsId = (Long) session.getAttribute("mahasiswaId");
        if (mhsId == null) return "redirect:/login";

        try {
            authService.updateProfil(mhsId, prodi, kelas, namaAsrama, nomorKamar, namaDosenWali, namaKontakAsrama);
            redirectAttributes.addFlashAttribute("success", "Data profil & kontak keasramaan berhasil diperbarui.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profil";
    }

    @PostMapping("/profil/password")
    public String gantiPassword(@RequestParam String passwordLama,
                                @RequestParam String passwordBaru,
                                @RequestParam String konfirmasiPassword,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long mhsId = (Long) session.getAttribute("mahasiswaId");
        if (mhsId == null) return "redirect:/login";

        try {
            authService.gantiPassword(mhsId, passwordLama, passwordBaru, konfirmasiPassword);
            redirectAttributes.addFlashAttribute("success", "Password berhasil diganti.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profil";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
