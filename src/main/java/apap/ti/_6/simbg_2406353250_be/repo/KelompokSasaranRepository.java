package apap.ti._6.simbg_2406353250_be.repo;

import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KelompokSasaranRepository extends JpaRepository<KelompokSasaran, String> {
    List<KelompokSasaran> findAllByOrderByIdAsc();
}