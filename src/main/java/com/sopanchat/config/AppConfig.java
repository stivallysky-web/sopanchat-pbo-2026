package com.sopanchat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

    /**
     * Encoder BCrypt untuk menyimpan password mahasiswa dalam bentuk hash.
     * Bean ini sengaja berdiri sendiri agar aplikasi tidak perlu mengaktifkan
     * seluruh Spring Security (halaman login tetap memakai sesi sederhana).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
