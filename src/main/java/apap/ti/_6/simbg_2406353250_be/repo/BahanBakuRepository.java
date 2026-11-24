package apap.ti._6.simbg_2406353250_be.repo;

import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BahanBakuRepository extends JpaRepository<BahanBaku, String> {
    List<BahanBaku> findByDeletedAtIsNullOrderByIdAsc();
    List<BahanBaku> findByDeletedAtIsNullAndDapurIdOrderByIdAsc(String dapurId);
    Optional<BahanBaku> findByIdAndDeletedAtIsNull(String id);
    boolean existsByNamaIgnoreCase(String nama);
    long countByStatusAndDeletedAtIsNull(String status);
    List<BahanBaku> findByDapurId(String dapurId);
    List<BahanBaku> findByUpdatedAtAfterOrderByIdAsc(LocalDateTime updatedSince);
}