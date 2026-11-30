# SopanChat IT Del

Generator draf pesan WhatsApp dan surat izin formal mahasiswa **Institut Teknologi Del** berbasis **Java 17 + Spring Boot 3.3** dan **Google Gemini AI** (opsional). Aplikasi membantu mahasiswa menyusun pesan perizinan yang sopan, baku, dan sesuai hierarki **CIS IT Del**.

---

## Fitur Utama

1. **Registrasi & Profil Hierarki Dinamis**
   - **MABA (Tingkat 1):** jalur izin asrama diarahkan ke **Abang/Kakak Asuh** terlebih dahulu.
   - **Mahasiswa Reguler (Tingkat 2–4):** jalur izin asrama langsung ke **Pembina Asrama**.
   - Kontak asrama, Pembina/Kakak Asuh, kamar, dan dosen wali dapat diperbarui di menu **Profil & Kontak Asrama**.

2. **Lima Kategori Perizinan**
   - **Izin Sakit & Klinik Del:** laporan sakit awal atau unggah foto/PDF surat keterangan sakit yang dibaca otomatis oleh Gemini (multimodal).
   - **Izin Keluar (IK):** konfirmasi ke Asrama, Dosen Wali, dan Dosen Mata Kuliah terdampak.
   - **Izin Bermalam (IB):** tujuan, jadwal berangkat, dan jadwal kembali.
   - **Izin Kolaboratif & Izin Ruangan:** permohonan resmi kepada BAAK IT Del.

3. **Riwayat & Draf Siap Kirim**
   - Dikelompokkan per kategori, dilengkapi tombol **Salin**, **Buka WhatsApp**, dan **Edit teks**.
   - Setiap draf menampilkan sumbernya: **Gemini AI** atau **Template cadangan**.

4. **Fallback Tanpa API Key**
   - Jika `GEMINI_API_KEY` belum diisi atau API gagal diakses, pesan tetap dibuat memakai template baku yang sopan.

---

## Perbaikan yang Sudah Dilakukan

- **Password tidak lagi disimpan plaintext.** Menggunakan BCrypt (`spring-security-crypto`). Password lama (plaintext) otomatis dimigrasikan ke hash saat login berhasil.
- **Pemeriksaan kepemilikan data.** Pengguna tidak dapat mengedit atau menghapus draf/riwayat milik mahasiswa lain.
- **Validasi input lebih ketat:** password minimal 6 karakter, konfirmasi password, waktu selesai tidak boleh mendahului waktu mulai, surat klinik wajib berupa file atau data manual, serta validasi format/ukuran file (maks. 8 MB).
- **Penanganan error yang rapi:** halaman error khusus (404/500), notifikasi kesalahan formulir, dan pengalihan yang aman.
- **Perbaikan akses data JPA:** fetch `daftarPesan` via `@EntityGraph` dan `open-in-view=false`, sehingga tidak ada `LazyInitializationException`.
- **Timeout & parsing respons Gemini** lebih aman, dengan log peringatan dan fallback otomatis.
- **Tampilan responsif baru:** sidebar mobile dengan overlay, header sticky, kartu statistik, toast notifikasi, empty state, serta form yang lebih konsisten dan mudah dipakai.
- **Keamanan sesi:** ID sesi diganti setelah login/registrasi (mitigasi session fixation).
- **Docker & dokumentasi** diperbarui (healthcheck MySQL, non-root container, `.dockerignore`).

---

## Teknologi

| Komponen | Keterangan |
|---|---|
| Bahasa | Java 17 |
| Framework | Spring Boot 3.3.5 (Web, Thymeleaf, Data JPA, Validation) |
| Database | MySQL / MariaDB (XAMPP), H2 untuk test |
| AI | Google Gemini API (`gemini-2.5-flash`, dapat diganti) |
| Keamanan | BCrypt (`spring-security-crypto`) |
| UI | Tailwind CSS (CDN) + Font Awesome |
| Build | Maven, Docker, Jenkins |

---

## Menjalankan Secara Lokal

### Prasyarat
- JDK 17+
- Maven 3.9+
- MySQL/MariaDB (mis. dari XAMPP)

### Langkah
1. Nyalakan **MySQL** di XAMPP. Database `sopanchat_del` akan dibuat otomatis.
2. (Opsional) Isi API key Gemini:
   - Edit `src/main/resources/application.properties`, atau
   - Set environment variable `GEMINI_API_KEY`.
3. Jalankan:
   ```bash
   mvn spring-boot:run
   ```
4. Buka `http://localhost:8080`.

### Akun Demo (opsional)
Set `APP_SEED_DEMO=true` sebelum menjalankan aplikasi untuk membuat akun contoh:

| NIM | Status | Password |
|---|---|---|
| `11S26001` | MABA | `sopanchat123` |
| `11S24010` | Reguler | `sopanchat123` |

---

## Konfigurasi Environment

| Variabel | Default | Keterangan |
|---|---|---|
| `SERVER_PORT` | `8080` | Port aplikasi |
| `DB_URL` | `jdbc:mysql://localhost:3306/sopanchat_del...` | URL database |
| `DB_USERNAME` | `root` | Username database |
| `DB_PASSWORD` | *(kosong)* | Password database |
| `GEMINI_API_KEY` | *(kosong)* | API key Gemini; kosong = mode template |
| `GEMINI_MODEL` | `gemini-2.5-flash` | Model Gemini |
| `APP_SEED_DEMO` | `false` | Buat akun demo saat start |

---

## Menjalankan Test

```bash
mvn clean test
```

Test mencakup:
- Polimorfisme hierarki MABA/Reguler.
- Validasi waktu dan penerima pesan.
- Hashing password, migrasi password lama, dan penolakan password salah.
- Pemeriksaan kepemilikan data (edit/hapus).
- Integrasi web: registrasi, dashboard, semua halaman formulir, pembuatan izin, edit/hapus riwayat, serta halaman error.

---

## Docker

```bash
# Build & jalankan aplikasi + MySQL
docker compose up --build
```

Aplikasi tersedia di `http://localhost:8080`. Untuk mengaktifkan AI:

```bash
GEMINI_API_KEY=xxx docker compose up --build
```

---

## Struktur Singkat

```
src/main/java/com/sopanchat
├── config/        # Bean konfigurasi & seeder demo
├── controller/    # Auth, Dashboard, Izin, global error handler
├── dto/           # DTO hasil ekstraksi surat klinik
├── model/         # Mahasiswa (MABA/Reguler) & 5 jenis izin
├── repository/    # Spring Data JPA
└── service/       # AuthService, PerizinanService, GeminiAiService

src/main/resources
├── templates/     # Thymeleaf (layout, dashboard, form, riwayat, profil, error)
└── application.properties
```

---

## Catatan Keamanan

- Password disimpan sebagai hash **BCrypt**.
- Otorisasi halaman memakai sesi (`mahasiswaId`) dan setiap operasi edit/hapus memverifikasi kepemilikan data.
- Aplikasi ini **belum** memakai Spring Security penuh (CSRF token, rate limiting, dan RBAC). Untuk produksi, disarankan menambahkan Spring Security, HTTPS, dan pembatasan akses endpoint.
- Jangan commit API key. Gunakan environment variable atau file `.env` yang tidak di-commit.

---

## Lisensi

Proyek akademik PBO 2026 — Institut Teknologi Del.
