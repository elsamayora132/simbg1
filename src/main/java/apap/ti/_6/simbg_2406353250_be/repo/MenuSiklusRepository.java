package apap.ti._6.simbg_2406353250_be.repo;

import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MenuSiklusRepository extends JpaRepository<MenuSiklus, String> {
    List<MenuSiklus> findByDeletedAtIsNull();
    Optional<MenuSiklus> findByIdAndDeletedAtIsNull(String id);
    boolean existsByKelompokSasaranIdAndTanggalAndStatusNot(String kelompokSasaranId, LocalDate tanggal, String status);
    boolean existsByKelompokSasaranIdAndResepIdAndTanggalBetweenAndStatusNot(String kelompokSasaranId, String resepId, LocalDate startDate, LocalDate endDate, String status);
    boolean existsByResepIdAndStatus(String resepId, String status);
    long countByStatusAndDeletedAtIsNull(String status);

    // Untuk job kedaluwarsa
    List<MenuSiklus> findByStatusInAndTanggalBeforeAndDeletedAtIsNull(List<String> statuses, LocalDate tanggal);

    @Query("SELECT COUNT(m) FROM MenuSiklus m WHERE m.status = 'Disetujui' AND m.deletedAt IS NULL AND MONTH(m.tanggal) = :bulan AND YEAR(m.tanggal) = :tahun")
    long countMenuDisetujuiBulanBerjalan(@Param("bulan") int bulan, @Param("tahun") int tahun);
    List<MenuSiklus> findByDapurId(String dapurId);
    List<MenuSiklus> findBySekolahIdAndTanggalAndStatusIgnoreCaseAndDeletedAtIsNull(String sekolahId, LocalDate tanggal, String status);
    
}