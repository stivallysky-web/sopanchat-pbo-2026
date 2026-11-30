package com.sopanchat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sopanchat.dto.HasilEkstraksiKlinikDTO;
import com.sopanchat.model.Mahasiswa;
import com.sopanchat.model.PengajuanIzin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class GeminiAiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiService.class);
    private static final long MAX_FILE_SIZE_BYTES = 8L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "heic", "pdf");

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.model:gemini-2.5-flash}")
    private String model;

    @Value("${gemini.api.base-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String baseUrl;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiAiService() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(15_000);
        requestFactory.setReadTimeout(60_000);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
        this.objectMapper = new ObjectMapper();
    }

    public boolean isApiKeyConfigured() {
        return apiKey != null && !apiKey.isBlank() && !apiKey.equals("YOUR_GEMINI_API_KEY");
    }

    public String generatePesanWhatsApp(PengajuanIzin izin, String tujuanPenerima) {
        Mahasiswa mhs = izin.getMahasiswa();

        if (!isApiKeyConfigured()) {
            return generateFallbackTemplate(izin, tujuanPenerima);
        }

        String prompt = String.format(
            "Anda adalah asisten penulisan komunikasi akademik resmi untuk mahasiswa Institut Teknologi Del (IT Del).\n" +
            "Buatkan SATU draf pesan WhatsApp yang sopan, ringkas, jelas, dan menggunakan Bahasa Indonesia standar/baku (JANGAN gunakan bahasa daerah atau sapaan non-baku).\n\n" +
            "IDENTITAS PENGIRIM:\n" +
            "- Nama: %s\n" +
            "- NIM: %s\n" +
            "- Status: %s\n" +
            "- Program Studi: %s\n" +
            "- Kelas: %s\n" +
            "- Asrama & Kamar: Asrama %s, Kamar %s\n\n" +
            "TUJUAN PENERIMA PESAN INI: %s\n\n" +
            "DETAIL PERIZINAN:\n%s\n\n" +
            "ATURAN FORMAT OUTPUT:\n" +
            "1. Awali dengan salam pembuka formal (contoh: 'Selamat pagi/siang/sore Bapak/Ibu...' atau 'Selamat pagi/siang/sore Abang/Kakak...' jika ditujukan ke Abang/Kakak Asuh).\n" +
            "2. Sertakan identitas lengkap mahasiswa (Nama, NIM, Prodi, Kelas, Asrama, Kamar) secara rapi.\n" +
            "3. Jelaskan maksud izin sesuai konteks penerima (misalnya memohon persetujuan CIS / bantuan pengantaran klinik / izin tidak mengikuti sesi mata kuliah).\n" +
            "4. Akhiri dengan ucapan terima kasih yang sopan.\n" +
            "5. Kembalikan HANYA teks pesan WhatsApp siap kirim tanpa penjelasan tambahan atau markdown code block.",
            mhs.getNamaLengkap(), mhs.getNim(), mhs.getKategoriMahasiswa(),
            mhs.getProdi(), mhs.getKelas(), mhs.getNamaAsrama(), mhs.getNomorKamar(),
            tujuanPenerima, izin.bangunKonteksSpesifik()
        );

        try {
            String generatedText = callGemini(List.of(Map.of("text", prompt)));
            if (generatedText == null || generatedText.isBlank()) {
                return generateFallbackTemplate(izin, tujuanPenerima);
            }
            return generatedText.trim();
        } catch (Exception e) {
            log.warn("Gagal membuat pesan dengan Gemini, memakai template cadangan: {}", e.getMessage());
            return generateFallbackTemplate(izin, tujuanPenerima);
        }
    }

    public HasilEkstraksiKlinikDTO ekstrakSuratKlinik(MultipartFile file) {
        if (file == null || file.isEmpty() || !isApiKeyConfigured()) {
            return placeholderKlinik();
        }

        validasiFile(file);

        try {
            String mimeType = resolveMimeType(file);
            String base64Data = Base64.getEncoder().encodeToString(file.getBytes());

            String instruction = "Baca gambar/dokumen Surat Keterangan Sakit dari Klinik Del ini. " +
                    "Ekstrak informasi berikut dalam format JSON murni tanpa markdown: " +
                    "{\"nomorSurat\": \"...\", \"diagnosa\": \"...\", \"periodeIstirahat\": \"...\"}. " +
                    "Contoh periodeIstirahat: '1 hari (05 Oktober 2026)'.";

            String rawText = callGemini(List.of(
                    Map.of("text", instruction),
                    Map.of("inline_data", Map.of(
                            "mime_type", mimeType,
                            "data", base64Data
                    ))
            ));

            rawText = rawText.replace("```json", "").replace("```", "").trim();
            JsonNode extracted = objectMapper.readTree(rawText);

            return new HasilEkstraksiKlinikDTO(
                extracted.path("nomorSurat").asText("Terlampir pada surat"),
                extracted.path("diagnosa").asText("Sesuai surat keterangan sakit"),
                extracted.path("periodeIstirahat").asText("Sesuai surat klinik")
            );
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Gagal membaca surat klinik dengan Gemini: {}", e.getMessage());
            return placeholderKlinik();
        }
    }

    public String generateFallbackTemplate(PengajuanIzin izin, String tujuanPenerima) {
        Mahasiswa mhs = izin.getMahasiswa();
        String sapaan = tujuanPenerima.startsWith("Abang/Kakak Asuh")
                ? "Selamat pagi/siang Abang/Kakak Asuh,"
                : "Selamat pagi/siang Bapak/Ibu " + tujuanPenerima + ",";

        return String.format(
            "%s\n\n" +
            "Mohon maaf mengganggu waktunya. Saya mahasiswa Institut Teknologi Del dengan identitas berikut:\n" +
            "Nama: %s\n" +
            "NIM: %s\n" +
            "Program Studi / Kelas: %s / %s\n" +
            "Asrama / Kamar: %s / Kamar %s\n\n" +
            "Bermaksud menyampaikan %s dengan rincian sebagai berikut:\n" +
            "%s\n\n" +
            "Demikian permohonan ini saya sampaikan. Atas perhatian dan persetujuan yang diberikan, saya ucapkan terima kasih.",
            sapaan,
            mhs.getNamaLengkap(),
            mhs.getNim(),
            mhs.getProdi(),
            mhs.getKelas(),
            mhs.getNamaAsrama(),
            mhs.getNomorKamar(),
            izin.getJenisIzinLabel(),
            izin.bangunKonteksSpesifik().replace("Instruksi Konteks:", "Keterangan:")
        );
    }

    private String callGemini(List<Map<String, Object>> parts) {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", parts))
        );

        String endpoint = String.format("%s/%s:generateContent?key=%s", baseUrl, model, apiKey);
        String responseJson = restClient.post()
                .uri(endpoint)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.size() == 0) {
                throw new IllegalStateException("Respons Gemini tidak memiliki candidates.");
            }
            JsonNode partsNode = candidates.get(0).path("content").path("parts");
            if (!partsNode.isArray() || partsNode.size() == 0) {
                throw new IllegalStateException("Respons Gemini tidak memiliki parts.");
            }
            return partsNode.get(0).path("text").asText("").trim();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Respons Gemini tidak dapat dibaca.", e);
        }
    }

    private void validasiFile(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Ukuran file surat maksimal 8 MB.");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = originalName.lastIndexOf('.');
        String extension = dot >= 0 ? originalName.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);

        boolean ekstensiDidukung = ALLOWED_EXTENSIONS.contains(extension);
        boolean tipeDidukung = contentType.startsWith("image/") || contentType.equals("application/pdf");
        if (!ekstensiDidukung && !tipeDidukung) {
            throw new IllegalArgumentException("Format surat harus berupa gambar (JPG/PNG/WEBP) atau PDF.");
        }
    }

    private String resolveMimeType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && (contentType.startsWith("image/") || contentType.equals("application/pdf"))) {
            return contentType;
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) return "application/pdf";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".heic")) return "image/heic";
        return "image/jpeg";
    }

    private HasilEkstraksiKlinikDTO placeholderKlinik() {
        return new HasilEkstraksiKlinikDTO(
                "Terlampir pada dokumen klinik",
                "Sakit (sesuai surat dokter Klinik Del)",
                "Sesuai keterangan dokter"
        );
    }
}
