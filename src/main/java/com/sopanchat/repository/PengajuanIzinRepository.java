package com.sopanchat.repository;

import com.sopanchat.model.Mahasiswa;
import com.sopanchat.model.PengajuanIzin;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PengajuanIzinRepository extends JpaRepository<PengajuanIzin, Long> {

    @EntityGraph(attributePaths = "daftarPesan")
    @Query("select distinct p from PengajuanIzin p where p.mahasiswa = :mahasiswa order by p.createdAt desc")
    List<PengajuanIzin> findByMahasiswaOrderByCreatedAtDesc(@Param("mahasiswa") Mahasiswa mahasiswa);

    Optional<PengajuanIzin> findByIdAndMahasiswaId(Long id, Long mahasiswaId);

    @EntityGraph(attributePaths = "daftarPesan")
    @Query("select distinct p from PengajuanIzin p where p.id = :id")
    Optional<PengajuanIzin> findWithDaftarPesanById(@Param("id") Long id);
}
