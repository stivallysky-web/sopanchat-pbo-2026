package com.sopanchat;

import com.sopanchat.model.PengajuanIzin;
import com.sopanchat.repository.MahasiswaRepository;
import com.sopanchat.repository.PengajuanIzinRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SopanChatWebIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MahasiswaRepository mahasiswaRepository;

    @Autowired
    private PengajuanIzinRepository pengajuanIzinRepository;

    @BeforeEach
    void bersihkanData() {
        pengajuanIzinRepository.deleteAll();
        mahasiswaRepository.deleteAll();
    }

    @Test
    void halamanLoginRegisterDanErrorTampil() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Masuk ke akun")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Buat akun mahasiswa")));

        mockMvc.perform(get("/halaman-tidak-ada"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Halaman Tidak Ditemukan")));
    }

    @Test
    void alurRegistrasiSampaiRiwayatDanEditHapus() throws Exception {
        MvcResult registrasi = mockMvc.perform(post("/register")
                        .param("tipeMahasiswa", "MABA")
                        .param("nim", "11S26999")
                        .param("namaLengkap", "Mahasiswa Uji")
                        .param("password", "rahasia123")
                        .param("konfirmasiPassword", "rahasia123")
                        .param("prodi", "S1 Informatika")
                        .param("kelas", "12IF1")
                        .param("namaAsrama", "Pniel")
                        .param("nomorKamar", "204")
                        .param("namaDosenWali", "Bapak Dosen")
                        .param("namaKontakAsrama", "Bang Kevin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) registrasi.getRequest().getSession(false);
        assertNotNull(session);

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mahasiswa Uji")))
                .andExpect(content().string(containsString("Jalur")));

        mockMvc.perform(get("/profil").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Keamanan Akun")));

        mockMvc.perform(get("/izin/sakit").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/izin/keluar").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/izin/bermalam").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/izin/kolaboratif").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/izin/ruangan").session(session)).andExpect(status().isOk());

        mockMvc.perform(post("/izin/keluar").session(session)
                        .param("rencanaBerangkat", "2026-11-21T13:00")
                        .param("rencanaKembali", "2026-11-21T16:00")
                        .param("keperluan", "Membeli kebutuhan praktikum")
                        .param("daftarMatkulTerdampak", "PBO - Bapak Dosen"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/riwayat?kategori=Izin+Keluar+%28IK%29"));

        mockMvc.perform(get("/riwayat").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Salin")))
                .andExpect(content().string(containsString("Membeli kebutuhan praktikum")));

        PengajuanIzin izin = pengajuanIzinRepository.findWithDaftarPesanById(
                pengajuanIzinRepository.findAll().get(0).getId()).orElseThrow();
        Long drafId = izin.getDaftarPesan().get(0).getId();

        mockMvc.perform(post("/pesan/{id}/edit", drafId).session(session)
                        .param("isiPesanGenerated", "Teks pesan yang sudah diedit")
                        .param("kategori", "SEMUA"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/riwayat").session(session))
                .andExpect(content().string(containsString("Teks pesan yang sudah diedit")));

        mockMvc.perform(post("/izin/{id}/hapus", izin.getId()).session(session)
                        .param("kategori", "SEMUA"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/riwayat").session(session))
                .andExpect(content().string(containsString("Belum ada riwayat pada kategori ini")));
    }

    @Test
    void penggunaLainTidakBisaMengeditAtauMenghapusData() throws Exception {
        MockHttpSession pemilik = daftar("11S26881", "Pemilik Data", "Bang Kevin");
        MockHttpSession penyusup = daftar("11S26882", "Bukan Pemilik", "Kak Grace");

        mockMvc.perform(post("/izin/bermalam").session(pemilik)
                        .param("rencanaBerangkat", "2026-11-21T20:00")
                        .param("rencanaKembali", "2026-11-22T08:00")
                        .param("tempatTujuan", "Rumah keluarga")
                        .param("keperluan", "Acara keluarga"))
                .andExpect(status().is3xxRedirection());

        PengajuanIzin izin = pengajuanIzinRepository.findWithDaftarPesanById(
                pengajuanIzinRepository.findAll().get(0).getId()).orElseThrow();
        Long drafId = izin.getDaftarPesan().get(0).getId();

        mockMvc.perform(post("/pesan/{id}/edit", drafId).session(penyusup)
                        .param("isiPesanGenerated", "Pesan yang disusupi")
                        .param("kategori", "SEMUA"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/izin/{id}/hapus", izin.getId()).session(penyusup)
                        .param("kategori", "SEMUA"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/riwayat").session(penyusup))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Belum ada riwayat pada kategori ini")));

        assertTrue(pengajuanIzinRepository.findById(izin.getId()).isPresent());
        assertNotEquals("Pesan yang disusupi",
                pengajuanIzinRepository.findWithDaftarPesanById(izin.getId()).orElseThrow()
                        .getDaftarPesan().get(0).getIsiPesanGenerated());
    }

    private MockHttpSession daftar(String nim, String nama, String kontak) throws Exception {
        MvcResult result = mockMvc.perform(post("/register")
                        .param("tipeMahasiswa", "REGULER")
                        .param("nim", nim)
                        .param("namaLengkap", nama)
                        .param("password", "rahasia123")
                        .param("konfirmasiPassword", "rahasia123")
                        .param("prodi", "S1 Informatika")
                        .param("kelas", "12IF1")
                        .param("namaAsrama", "Silo")
                        .param("nomorKamar", "310")
                        .param("namaKontakAsrama", kontak))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
