package com.sopanchat.config;

import com.sopanchat.repository.MahasiswaRepository;
import com.sopanchat.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Akun contoh untuk demo/pengujian tampilan.
 * Aktifkan dengan environment variable APP_SEED_DEMO=true.
 */
@Component
@ConditionalOnProperty(name = "app.seed-demo", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String DEMO_PASSWORD = "sopanchat123";

    private final MahasiswaRepository mahasiswaRepository;
    private final AuthService authService;

    public DemoDataSeeder(MahasiswaRepository mahasiswaRepository, AuthService authService) {
        this.mahasiswaRepository = mahasiswaRepository;
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        boolean dibuat = false;

        if (!mahasiswaRepository.existsByNim("11S26001")) {
            authService.register("MABA", "11S26001", "Budi Santoso", DEMO_PASSWORD,
                    "S1 Informatika", "12IF1", "Pniel", "204", "Bapak/Ibu Dosen Wali", "Bang Kevin");
            dibuat = true;
        }

        if (!mahasiswaRepository.existsByNim("11S24010")) {
            authService.register("REGULER", "11S24010", "Siti Aminah", DEMO_PASSWORD,
                    "S1 Sistem Informasi", "12SI2", "Silo", "310", "Ibu Dosen Wali", "Ibu Sarah");
            dibuat = true;
        }

        if (dibuat) {
            log.info("Akun demo dibuat: 11S26001 (MABA) dan 11S24010 (Reguler), password: {}", DEMO_PASSWORD);
        }
    }
}
