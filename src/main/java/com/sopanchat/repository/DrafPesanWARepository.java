package com.sopanchat.repository;

import com.sopanchat.model.DrafPesanWA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DrafPesanWARepository extends JpaRepository<DrafPesanWA, Long> {

    Optional<DrafPesanWA> findByIdAndPengajuanIzinMahasiswaId(Long id, Long mahasiswaId);
}
