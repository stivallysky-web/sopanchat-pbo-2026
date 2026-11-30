package com.sopanchat.repository;

import com.sopanchat.model.Mahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MahasiswaRepository extends JpaRepository<Mahasiswa, Long> {
    Optional<Mahasiswa> findByNim(String nim);
    boolean existsByNim(String nim);
}
