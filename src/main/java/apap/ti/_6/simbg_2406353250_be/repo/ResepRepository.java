package apap.ti._6.simbg_2406353250_be.repo;

import apap.ti._6.simbg_2406353250_be.models.Resep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResepRepository extends JpaRepository<Resep, String> {
    List<Resep> findByDeletedAtIsNull();
    Optional<Resep> findByIdAndDeletedAtIsNull(String id);
    boolean existsByKelompokSasaranIdAndNamaMenuIgnoreCase(String kelompokSasaranId, String namaMenu);
    long countByStatusAndDeletedAtIsNull(String status);

    // Hanya hitung AVG biaya dari resep yang berstatus 'Layak'
    @Query("SELECT AVG(r.biayaPerPorsi) FROM Resep r WHERE r.status = 'Layak' AND r.deletedAt IS NULL")
    Double findAverageBiayaPerPorsi();
}