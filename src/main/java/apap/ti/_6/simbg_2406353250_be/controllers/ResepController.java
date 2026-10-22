package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.services.resep.ResepService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resep")
public class ResepController {

    private final ResepService resepService;

    public ResepController(ResepService resepService) {
        this.resepService = resepService;
    }

    @GetMapping
    public BaseResponse<List<ResepResponse>> getAllResep() {
        return BaseResponse.success(resepService.getAllResep(), "Success");
    }

    @GetMapping("/{id}")
    public BaseResponse<ResepResponse> getResepById(@PathVariable String id) {
        return BaseResponse.success(resepService.getResepById(id), "Success");
    }

    @PostMapping
    public BaseResponse<ResepResponse> createResep(@Valid @RequestBody CreateResepRequest request) {
        return BaseResponse.success(resepService.createResep(request), "Success");
    }

    @PutMapping("/{id}")
    public BaseResponse<ResepResponse> updateResep(@PathVariable String id,
                                                   @Valid @RequestBody UpdateResepRequest request) {
        return BaseResponse.success(resepService.updateResep(id, request), "Success");
    }

    @PutMapping("/{id}/bahan")
    public BaseResponse<ResepResponse> updateResepBahan(@PathVariable String id,
                                                        @Valid @RequestBody UpdateResepBahanRequest request) {
        return BaseResponse.success(resepService.updateResepBahan(id, request), "Success");
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Void> deleteResep(@PathVariable String id) {
        resepService.softDeleteResep(id);
        return BaseResponse.success(null, "Success");
    }
}