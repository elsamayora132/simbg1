package apap.ti._6.simbg_2406353250_be.repo;

import apap.ti._6.simbg_2406353250_be.models.ResepBahan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResepBahanRepository extends JpaRepository<ResepBahan, String> {
    List<ResepBahan> findByBahanId(String bahanId);
    boolean existsByBahanIdAndResepStatusNot(String bahanId, String status);
}