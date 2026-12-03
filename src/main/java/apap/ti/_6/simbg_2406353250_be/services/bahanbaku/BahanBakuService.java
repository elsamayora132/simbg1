package apap.ti._6.simbg_2406353250_be.services.bahanbaku;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;

import java.util.List;

public interface BahanBakuService {
    List<BahanBakuResponse> getAllBahanBaku();
    List<BahanBaku> getAllBahanBakuEntity();
    BahanBakuResponse getBahanBakuById(String id);
    BahanBakuResponse createBahanBaku(CreateBahanBakuRequest request);
    BahanBakuResponse updateBahanBaku(String id, CreateBahanBakuRequest request);
    BahanBakuResponse softDeleteBahanBaku(String id);
}