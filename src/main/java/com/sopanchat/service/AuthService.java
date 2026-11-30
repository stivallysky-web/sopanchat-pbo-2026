package com.sopanchat.service;

import com.sopanchat.model.Mahasiswa;
import com.sopanchat.model.MahasiswaBaru;
import com.sopanchat.model.MahasiswaReguler;
import com.sopanchat.repository.MahasiswaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final MahasiswaRepository mahasiswaRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(MahasiswaRepository mahasiswaRepository, PasswordEncoder passwordEncoder) {
        this.mahasiswaRepository = mahasiswaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Mahasiswa register(String tipeMahasiswa, String nim, String namaLengkap, String password,
                              String prodi, String kelas, String namaAsrama, String nomorKamar,
                              String namaDosenWali, String namaKontakAsrama) {
        nim = wajibIsi(nim, "NIM");
        namaLengkap = wajibIsi(namaLengkap, "Nama lengkap");
        prodi = wajibIsi(prodi, "Program studi");
        kelas = wajibIsi(kelas, "Kelas");
        namaAsrama = wajibIsi(namaAsrama, "Nama asrama");
        nomorKamar = wajibIsi(nomorKamar, "Nomor kamar");
        namaKontakAsrama = wajibIsi(namaKontakAsrama, "Nama kontak asrama");
        validasiPassword(password);

        if (mahasiswaRepository.existsByNim(nim)) {
            throw new IllegalArgumentException("NIM " + nim + " sudah terdaftar. Silakan login.");
        }

        Mahasiswa mhs;
        if ("MABA".equalsIgnoreCase(tipeMahasiswa)) {
            MahasiswaBaru maba = new MahasiswaBaru();
            maba.setNamaAbangKakakAsuh(namaKontakAsrama);
            mhs = maba;
        } else if ("REGULER".equalsIgnoreCase(tipeMahasiswa)) {
            MahasiswaReguler reg = new MahasiswaReguler();
            reg.setNamaPembinaAsrama(namaKontakAsrama);
            mhs = reg;
        } else {
            throw new IllegalArgumentException("Status mahasiswa tidak dikenali. Pilih MABA atau Mahasiswa Reguler.");
        }

        mhs.setNim(nim);
        mhs.setNamaLengkap(namaLengkap);
        mhs.setPassword(passwordEncoder.encode(password));
        mhs.setProdi(prodi);
        mhs.setKelas(kelas);
        mhs.setNamaAsrama(namaAsrama);
        mhs.setNomorKamar(nomorKamar);
        mhs.setNamaDosenWali(trimToNull(namaDosenWali));

        return mahasiswaRepository.save(mhs);
    }

    @Transactional
    public Mahasiswa login(String nim, String password) {
        nim = wajibIsi(nim, "NIM");
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }

        Mahasiswa mhs = mahasiswaRepository.findByNim(nim)
                .orElseThrow(() -> new IllegalArgumentException("NIM tidak ditemukan."));

        String tersimpan = mhs.getPassword() == null ? "" : mhs.getPassword();
        boolean cocok;
        if (isBcryptHash(tersimpan)) {
            cocok = passwordEncoder.matches(password, tersimpan);
        } else {
            // Kompatibilitas data lama yang masih menyimpan password plaintext.
            cocok = tersimpan.equals(password);
            if (cocok) {
                mhs.setPassword(passwordEncoder.encode(password));
                mahasiswaRepository.save(mhs);
            }
        }

        if (!cocok) {
            throw new IllegalArgumentException("Password salah.");
        }
        return mhs;
    }

    @Transactional
    public void gantiPassword(Long mahasiswaId, String passwordLama, String passwordBaru, String konfirmasiPassword) {
        Mahasiswa mhs = mahasiswaRepository.findById(mahasiswaId)
                .orElseThrow(() -> new IllegalArgumentException("Data mahasiswa tidak ditemukan."));

        String tersimpan = mhs.getPassword() == null ? "" : mhs.getPassword();
        boolean cocok = isBcryptHash(tersimpan)
                ? passwordEncoder.matches(passwordLama == null ? "" : passwordLama, tersimpan)
                : tersimpan.equals(passwordLama);
        if (!cocok) {
            throw new IllegalArgumentException("Password lama tidak sesuai.");
        }

        validasiPassword(passwordBaru);
        if (!passwordBaru.equals(konfirmasiPassword)) {
            throw new IllegalArgumentException("Konfirmasi password baru tidak sama.");
        }
        if (passwordBaru.equals(passwordLama)) {
            throw new IllegalArgumentException("Password baru harus berbeda dari password lama.");
        }

        mhs.setPassword(passwordEncoder.encode(passwordBaru));
        mahasiswaRepository.save(mhs);
    }

    @Transactional
    public Mahasiswa updateProfil(Long mahasiswaId, String prodi, String kelas, String namaAsrama,
                                  String nomorKamar, String namaDosenWali, String namaKontakAsrama) {
        Mahasiswa mhs = mahasiswaRepository.findById(mahasiswaId)
                .orElseThrow(() -> new IllegalArgumentException("Data mahasiswa tidak ditemukan."));

        mhs.setProdi(wajibIsi(prodi, "Program studi"));
        mhs.setKelas(wajibIsi(kelas, "Kelas"));
        mhs.setNamaAsrama(wajibIsi(namaAsrama, "Nama asrama"));
        mhs.setNomorKamar(wajibIsi(nomorKamar, "Nomor kamar"));
        mhs.setNamaDosenWali(trimToNull(namaDosenWali));

        String kontak = wajibIsi(namaKontakAsrama, "Nama kontak asrama");
        if (mhs instanceof MahasiswaBaru maba) {
            maba.setNamaAbangKakakAsuh(kontak);
        } else if (mhs instanceof MahasiswaReguler reg) {
            reg.setNamaPembinaAsrama(kontak);
        }

        return mahasiswaRepository.save(mhs);
    }

    @Transactional(readOnly = true)
    public Mahasiswa findById(Long id) {
        return id == null ? null : mahasiswaRepository.findById(id).orElse(null);
    }

    private static boolean isBcryptHash(String value) {
        return value != null && value.matches("^\\$2[aby]?\\$\\d{2}\\$.{53}$");
    }

    private static void validasiPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter.");
        }
    }

    private static String wajibIsi(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return value.trim();
    }

    private static String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
