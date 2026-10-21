package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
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
        return BaseResponse.success(resepService.getAllResep(), "Berhasil mengambil seluruh resep");
    }

    @GetMapping("/{id}")
    public BaseResponse<ResepResponse> getResepById(@PathVariable String id) {
        return BaseResponse.success(resepService.getResepById(id), "Berhasil mengambil detail resep");
    }

    @PostMapping
    public BaseResponse<ResepResponse> createResep(@Valid @RequestBody CreateResepRequest request) {
        return BaseResponse.success(resepService.createResep(request), "Berhasil membuat resep baru");
    }

    @PutMapping("/{id}")
    public BaseResponse<ResepResponse> updateResep(@PathVariable String id, @Valid @RequestBody CreateResepRequest request) {
        return BaseResponse.success(resepService.updateResep(id, request), "Berhasil memperbarui resep");
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Void> deleteResep(@PathVariable String id) {
        resepService.softDeleteResep(id);
        return BaseResponse.success(null, "Berhasil menonaktifkan resep");
    }
}