package apap.ti._6.simbg_2406353250_be.services.resep;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.models.Resep;

import java.util.List;

public interface ResepService {
    List<ResepResponse> getAllResep();
    List<Resep> getAllResepEntity();
    ResepResponse getResepById(String id);
    ResepResponse createResep(CreateResepRequest request);
    ResepResponse updateResep(String id, CreateResepRequest request);
    void softDeleteResep(String id);
}