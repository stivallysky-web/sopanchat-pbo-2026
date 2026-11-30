package com.sopanchat;

import com.sopanchat.model.*;
import com.sopanchat.repository.DrafPesanWARepository;
import com.sopanchat.repository.MahasiswaRepository;
import com.sopanchat.repository.PengajuanIzinRepository;
import com.sopanchat.service.AuthService;
import com.sopanchat.service.GeminiAiService;
import com.sopanchat.service.PerizinanService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SopanChatPboTests {

    @Test
    void testHierarkiMabaDanReguler_Polymorphism() {
        MahasiswaBaru maba = new MahasiswaBaru();
        maba.setNim("11S26001");
        maba.setNamaLengkap("Budi Santoso");
        maba.setNamaAbangKakakAsuh("Bang Kevin");

        MahasiswaReguler reguler = new MahasiswaReguler();
        reguler.setNim("11S24010");
        reguler.setNamaLengkap("Siti Aminah");
        reguler.setNamaPembinaAsrama("Ibu Sarah");

        assertTrue(maba.isMaba());
        assertEquals("Abang/Kakak Asuh (Bang Kevin)", maba.getKontakAsramaUtama());

        assertFalse(reguler.isMaba());
        assertEquals("Pembina Asrama (Ibu Sarah)", reguler.getKontakAsramaUtama());
    }

    @Test
    void testIzinSakitMabaVsSuratKlinik() {
        MahasiswaBaru maba = new MahasiswaBaru();
        maba.setNim("11S26001");
        maba.setNamaLengkap("Budi Santoso");
        maba.setNamaAbangKakakAsuh("Kak Grace");

        IzinSakit izinAwal = new IzinSakit();
        izinAwal.setMahasiswa(maba);
        izinAwal.setKeperluan("Demam");
        izinAwal.setDaftarDosenMatkul("Pak Johannes");
        izinAwal.setAdaSuratKlinik(false);

        List<String> penerimaAwal = izinAwal.tentukanDaftarPenerima();
        assertEquals(2, penerimaAwal.size());
        assertTrue(penerimaAwal.get(0).contains("Abang/Kakak Asuh (Kak Grace)"));

        IzinSakit izinKlinik = new IzinSakit();
        izinKlinik.setMahasiswa(maba);
        izinKlinik.setKeperluan("Istirahat Klinik");
        izinKlinik.setAdaSuratKlinik(true);
        izinKlinik.setNamaPembinaTujuanKlinik("Bapak Andre");
        izinKlinik.setDaftarDosenMatkul("Pak Johannes");

        List<String> penerimaKlinik = izinKlinik.tentukanDaftarPenerima();
        assertTrue(penerimaKlinik.get(0).contains("Pembina Asrama (Bapak Andre)"));
    }

    @Test
    void testIzinKeluarDanValidasiEncapsulationWaktu() {
        MahasiswaReguler mhs = new MahasiswaReguler();
        mhs.setNim("11S25050");
        mhs.setNamaLengkap("Stivent");
        mhs.setNamaPembinaAsrama("Bapak Pembina");
        mhs.setNamaDosenWali("Ibu Dosen Wali");

        IzinKeluar ik = new IzinKeluar();
        ik.setMahasiswa(mhs);
        ik.setKeperluan("Memperbaiki HP");
        ik.setDaftarMatkulTerdampak("Jaringan Komputer (10S2001)");

        LocalDateTime berangkat = LocalDateTime.of(2026, 11, 20, 13, 0);
        LocalDateTime kembaliInvalid = LocalDateTime.of(2026, 11, 20, 11, 0);
        LocalDateTime kembaliValid = LocalDateTime.of(2026, 11, 20, 15, 0);

        ik.setRencanaBerangkat(berangkat);
        assertThrows(IllegalArgumentException.class, () -> ik.setRencanaKembali(kembaliInvalid));

        ik.setRencanaKembali(kembaliValid);
        List<String> penerima = ik.tentukanDaftarPenerima();
        assertEquals(3, penerima.size());
    }

    @Test
    void testIzinKolaboratifDanRuanganKeBaak() {
        MahasiswaReguler ketuaKelas = new MahasiswaReguler();
        ketuaKelas.setNim("11S25012");
        ketuaKelas.setNamaLengkap("Kevin Siregar");

        IzinRuangan ir = new IzinRuangan();
        ir.setMahasiswa(ketuaKelas);
        ir.setNamaRuangan("GD 722");
        ir.setKeperluan("Kuliah Pengganti PBO");

        assertEquals(List.of("BAAK Institut Teknologi Del"), ir.tentukanDaftarPenerima());
    }

    @Test
    void testValidasiWaktuRuanganDanKolaboratif() {
        LocalDateTime mulai = LocalDateTime.of(2026, 11, 21, 10, 0);
        LocalDateTime selesaiInvalid = LocalDateTime.of(2026, 11, 21, 9, 0);

        IzinRuangan ruangan = new IzinRuangan();
        ruangan.setWaktuMulai(mulai);
        assertThrows(IllegalArgumentException.class, () -> ruangan.setWaktuSelesai(selesaiInvalid));

        IzinKolaboratif kolaboratif = new IzinKolaboratif();
        kolaboratif.setWaktuMulai(mulai);
        assertThrows(IllegalArgumentException.class, () -> kolaboratif.setWaktuSelesai(selesaiInvalid));

        assertDoesNotThrow(() -> ruangan.setWaktuSelesai(mulai.plusHours(2)));
        assertDoesNotThrow(() -> kolaboratif.setWaktuSelesai(mulai.plusHours(2)));
    }

    @Test
    void testFallbackTemplateMemuatIdentitasMahasiswa() {
        MahasiswaReguler mhs = new MahasiswaReguler();
        mhs.setNim("11S25099");
        mhs.setNamaLengkap("Maria Lumban");
        mhs.setProdi("S1 Informatika");
        mhs.setKelas("12IF3");
        mhs.setNamaAsrama("Nazareth");
        mhs.setNomorKamar("105");

        IzinKeluar izin = new IzinKeluar();
        izin.setMahasiswa(mhs);
        izin.setKeperluan("Membeli kebutuhan praktikum");
        izin.setRencanaBerangkat(LocalDateTime.of(2026, 11, 21, 13, 0));
        izin.setRencanaKembali(LocalDateTime.of(2026, 11, 21, 16, 0));

        String pesan = new GeminiAiService().generateFallbackTemplate(izin, "Pembina Asrama (Ibu Sarah)");

        assertTrue(pesan.contains("Maria Lumban"));
        assertTrue(pesan.contains("11S25099"));
        assertTrue(pesan.contains("12IF3"));
        assertTrue(pesan.contains("Nazareth"));
        assertTrue(pesan.contains("Izin Keluar (IK)"));
    }

    @Test
    void testRegisterMenyimpanPasswordDalamBentukHash() {
        MahasiswaRepository repository = mock(MahasiswaRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        AuthService authService = new AuthService(repository, encoder);

        when(repository.existsByNim("11S26077")).thenReturn(false);
        when(repository.save(any(Mahasiswa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mahasiswa hasil = authService.register("REGULER", "11S26077", "Test User", "rahasia123",
                "S1 Informatika", "12IF1", "Silo", "201", "Dosen Wali", "Ibu Pembina");

        assertNotEquals("rahasia123", hasil.getPassword());
        assertTrue(encoder.matches("rahasia123", hasil.getPassword()));
        verify(repository).save(hasil);
    }

    @Test
    void testLoginMemigrasiPasswordPlaintextLamaMenjadiHash() {
        MahasiswaRepository repository = mock(MahasiswaRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        AuthService authService = new AuthService(repository, encoder);

        MahasiswaReguler lama = new MahasiswaReguler();
        lama.setNim("11S23001");
        lama.setNamaLengkap("Akun Lama");
        lama.setPassword("passwordlama");

        when(repository.findByNim("11S23001")).thenReturn(Optional.of(lama));
        when(repository.save(any(Mahasiswa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mahasiswa hasil = authService.login("11S23001", "passwordlama");

        assertTrue(hasil.getPassword().startsWith("$2"));
        assertTrue(encoder.matches("passwordlama", hasil.getPassword()));
        verify(repository).save(lama);
    }

    @Test
    void testLoginMenolakPasswordSalah() {
        MahasiswaRepository repository = mock(MahasiswaRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        AuthService authService = new AuthService(repository, encoder);

        MahasiswaReguler mhs = new MahasiswaReguler();
        mhs.setNim("11S23002");
        mhs.setNamaLengkap("Akun Hash");
        mhs.setPassword(encoder.encode("benar123"));

        when(repository.findByNim("11S23002")).thenReturn(Optional.of(mhs));

        assertThrows(IllegalArgumentException.class, () -> authService.login("11S23002", "salah123"));
    }

    @Test
    void testHapusDanEditHanyaUntukPemilikData() {
        PengajuanIzinRepository izinRepo = mock(PengajuanIzinRepository.class);
        DrafPesanWARepository drafRepo = mock(DrafPesanWARepository.class);
        PerizinanService service = new PerizinanService(izinRepo, drafRepo, new GeminiAiService());

        when(izinRepo.findByIdAndMahasiswaId(1L, 99L)).thenReturn(Optional.empty());
        when(drafRepo.findByIdAndPengajuanIzinMahasiswaId(2L, 99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.hapusPengajuanIzin(1L, 99L));
        assertThrows(IllegalArgumentException.class, () -> service.updateIsiDrafPesan(2L, 99L, "Teks baru"));
        verify(izinRepo, never()).delete(any());
    }

    @Test
    void testSuratKlinikWajibFileAtauDataManual() {
        PerizinanService service = new PerizinanService(
                mock(PengajuanIzinRepository.class),
                mock(DrafPesanWARepository.class),
                new GeminiAiService());

        MahasiswaBaru mhs = new MahasiswaBaru();
        mhs.setNim("11S26088");
        mhs.setNamaLengkap("Maba Test");

        assertThrows(IllegalArgumentException.class,
                () -> service.buatIzinSuratKlinik(mhs, null, "Bapak Pembina",
                        null, null, "  ", null, null));
    }
}
